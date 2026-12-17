package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Clock;
import java.time.LocalDate;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipException;

import org.springframework.web.multipart.MultipartFile;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;

/**
 * <p>
 * Stores a multipart upload in object storage: streams it to a generated file in a private,
 * owner-only temp folder, optionally inflates gzip content, writes it to the {@link ObjectStorage}
 * under the key built from {@link UploadOptions}, and always deletes the temp file.
 * </p>
 * <p>
 * Moved from spice-service's in-app-analytics upload (UHIS-3757) so user-service support uploads
 * can share it. Failures are thrown as {@link SpiceValidation} with the
 * {@code Constants.UPLOAD_ERROR_*} codes, which each calling service resolves in its own
 * {@code error_messages.properties}:
 * </p>
 * <ul>
 *     <li>{@code 1513}: the upload could not be read or written to the temp folder</li>
 *     <li>{@code 1514}: the storage provider call failed (safe to retry)</li>
 *     <li>{@code 1516}: gzip content was invalid (only when inflating)</li>
 *     <li>{@code 1517}: inflated content exceeded the limit (only when inflating)</li>
 * </ul>
 * <p>
 * A plain class, not a Spring component: each service creates its own instance as a bean.
 * </p>
 */
public class MultipartFileUploader {

    private final ObjectStorage storage;

    private final Path privateTempDirectory;

    private final String tempPrefix;

    private final Clock clock;

    /**
     * Creates the uploader and the private temp folder (owner-only permissions).
     *
     * @param storage     the bucket to write to
     * @param tempDirPath folder for temp files; created if missing
     * @param tempPrefix  prefix of the generated temp file names
     * @throws UncheckedIOException if the temp folder cannot be created or restricted
     */
    public MultipartFileUploader(ObjectStorage storage, String tempDirPath, String tempPrefix) {
        this(storage, tempDirPath, tempPrefix, Clock.systemUTC());
    }

    /**
     * As {@link #MultipartFileUploader(ObjectStorage, String, String)}, with the clock used for
     * date sub-folders.
     */
    public MultipartFileUploader(ObjectStorage storage, String tempDirPath, String tempPrefix, Clock clock) {
        this.storage = storage;
        this.tempPrefix = tempPrefix;
        this.clock = clock;
        try {
            Path tempDir = Path.of(tempDirPath);
            Files.createDirectories(tempDir);
            restrictToOwner(tempDir, true);
            this.privateTempDirectory = tempDir;
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to initialize upload temp directory: " + tempDirPath, exception);
        }
    }

    /**
     * Stores the upload as described by the options.
     *
     * @param file    the multipart file
     * @param options folder, naming, gzip handling and log event
     * @return the stored object's key and size
     * @throws SpiceValidation with a {@code Constants.UPLOAD_ERROR_*} code on failure
     */
    public StoredObject upload(MultipartFile file, UploadOptions options) {
        File tempFile = null;
        try {
            TempUpload tempUpload = toTempFile(file, options);
            tempFile = tempUpload.file();
            String objectName = options.objectNamer().name(file.getOriginalFilename(), tempUpload.gzipped());
            String objectKey = options.dateFolders()
                    ? StorageFileNames.objectPath(options.folder(), LocalDate.now(clock), objectName)
                    : StorageFileNames.objectPath(options.folder(), objectName);
            store(tempFile, objectKey, options.logEvent());
            return new StoredObject(objectKey, tempUpload.size(), tempUpload.gzipped());
        } finally {
            deleteTempFile(tempFile);
        }
    }

    /**
     * @param objectKey the full object key
     * @return the object URL from the underlying storage
     */
    public String url(String objectKey) {
        return storage.url(objectKey);
    }

    private void store(File file, String objectKey, String logEvent) {
        try {
            storage.put(file, objectKey);
            Logger.logInfo(Constants.UPLOAD_LOG_EVENT_PREFIX + logEvent + " status=success provider=" + storage.provider()
                    + " bucket=" + storage.bucketName()
                    + " path=" + objectKey);
        } catch (Exception exception) {
            Logger.logError(Constants.UPLOAD_LOG_EVENT_PREFIX + logEvent + " status=failure provider=" + storage.provider()
                    + " bucket=" + storage.bucketName()
                    + " path=" + objectKey
                    + " error=" + exception.getMessage(), exception);
            throw new SpiceValidation(Constants.UPLOAD_ERROR_STORAGE, exception.getMessage());
        }
    }

    /**
     * Streams the multipart payload to a generated file under the private temp folder, inflating it
     * first if asked and it is gzip. The client filename is never used as a local path.
     */
    private TempUpload toTempFile(MultipartFile file, UploadOptions options) {
        Path tempFile = null;
        try {
            tempFile = Files.createTempFile(privateTempDirectory, tempPrefix, Constants.STORAGE_TEMP_SUFFIX);
            restrictToOwner(tempFile, false);
            boolean gzipped = false;
            long size;
            try (BufferedInputStream source = new BufferedInputStream(new SourceStream(file.getInputStream()))) {
                if (options.inflateGzip()) {
                    gzipped = isGzip(source);
                }
                if (gzipped) {
                    size = writeDecompressed(source, tempFile, options);
                } else {
                    size = Files.copy(source, tempFile, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            return new TempUpload(tempFile.toFile(), gzipped, size);
        } catch (SpiceValidation exception) {
            deleteTempFile(tempFile);
            throw exception;
        } catch (SourceReadException exception) {
            // The upload itself could not be read (e.g. client disconnected mid-stream with lazy
            // multipart parsing). Not a gzip format problem, so report it as a read/convert failure.
            deleteTempFile(tempFile);
            Logger.logError(Constants.UPLOAD_LOG_EVENT_PREFIX + options.logEvent() + " Failed to read upload stream", exception);
            throw new SpiceValidation(Constants.UPLOAD_ERROR_CONVERT, exception.getMessage());
        } catch (ZipException | EOFException exception) {
            deleteTempFile(tempFile);
            Logger.logError(Constants.UPLOAD_LOG_EVENT_PREFIX + options.logEvent() + " Invalid gzip content in upload", exception);
            throw new SpiceValidation(Constants.UPLOAD_ERROR_INVALID_GZIP, exception.getMessage());
        } catch (IOException exception) {
            deleteTempFile(tempFile);
            Logger.logError(Constants.UPLOAD_LOG_EVENT_PREFIX + options.logEvent() + " Failed to write upload to temp file", exception);
            throw new SpiceValidation(Constants.UPLOAD_ERROR_CONVERT, exception.getMessage());
        }
    }

    /**
     * Peeks at the first two bytes without consuming them.
     */
    private boolean isGzip(BufferedInputStream source) throws IOException {
        source.mark(2);
        int first = source.read();
        int second = source.read();
        source.reset();
        return first == Constants.GZIP_MAGIC_FIRST_BYTE && second == Constants.GZIP_MAGIC_SECOND_BYTE;
    }

    /**
     * Inflates the gzip stream into the target file, failing once the inflated size exceeds the cap.
     *
     * @return the number of inflated bytes written
     */
    private long writeDecompressed(InputStream source, Path target, UploadOptions options) throws IOException {
        long limit = options.maxInflatedSize() == null ? Long.MAX_VALUE : options.maxInflatedSize().toBytes();
        long written = 0;
        byte[] buffer = new byte[Constants.UPLOAD_BUFFER_SIZE];
        try (GZIPInputStream gzip = new GZIPInputStream(source, Constants.UPLOAD_BUFFER_SIZE);
             OutputStream out = Files.newOutputStream(target)) {
            int read;
            while ((read = gzip.read(buffer)) != -1) {
                written += read;
                if (written > limit) {
                    throw new SpiceValidation(Constants.UPLOAD_ERROR_TOO_LARGE,
                            "Decompressed file exceeds " + options.maxInflatedSize());
                }
                out.write(buffer, 0, read);
            }
        }
        return written;
    }

    private static void restrictToOwner(Path path, boolean directory) throws IOException {
        if (path.getFileSystem().supportedFileAttributeViews().contains(Constants.POSIX_FILE_VIEW)) {
            Files.setPosixFilePermissions(path, PosixFilePermissions.fromString(
                    directory ? Constants.POSIX_OWNER_RWX : Constants.POSIX_OWNER_RW));
            return;
        }
        File file = path.toFile();
        if (!file.setReadable(true, true) || !file.setWritable(true, true)
                || !file.setExecutable(directory, true)) {
            throw new IOException("Unable to restrict temp path permissions: " + path);
        }
    }

    private static void deleteTempFile(Path path) {
        if (path != null) {
            deleteTempFile(path.toFile());
        }
    }

    private static void deleteTempFile(File file) {
        if (file == null) {
            return;
        }
        try {
            Files.deleteIfExists(file.toPath());
        } catch (IOException exception) {
            Logger.logError("Failed to delete upload temp file: " + file.getAbsolutePath(), exception);
        }
    }

    private record TempUpload(File file, boolean gzipped, long size) {
    }

    /**
     * Marks an {@link IOException} thrown by the uploaded stream itself, so it is not mistaken for a
     * gzip format error raised by {@link GZIPInputStream} (both can surface as {@link EOFException}).
     */
    private static final class SourceReadException extends IOException {
        private static final long serialVersionUID = 1L;

        SourceReadException(IOException cause) {
            super(cause.getMessage(), cause);
        }
    }

    /**
     * Wraps the multipart input stream and tags every read failure as {@link SourceReadException}.
     */
    private static final class SourceStream extends FilterInputStream {

        SourceStream(InputStream in) {
            super(in);
        }

        @Override
        public int read() throws IOException {
            try {
                return super.read();
            } catch (IOException exception) {
                throw new SourceReadException(exception);
            }
        }

        @Override
        public int read(byte[] buffer, int offset, int length) throws IOException {
            try {
                return super.read(buffer, offset, length);
            } catch (IOException exception) {
                throw new SourceReadException(exception);
            }
        }

        @Override
        public long skip(long count) throws IOException {
            try {
                return super.skip(count);
            } catch (IOException exception) {
                throw new SourceReadException(exception);
            }
        }

        @Override
        public int available() throws IOException {
            try {
                return super.available();
            } catch (IOException exception) {
                throw new SourceReadException(exception);
            }
        }
    }
}
