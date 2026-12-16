package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPOutputStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartFile;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MultipartFileUploaderTest {

    @Mock
    private ObjectStorage storage;

    @Mock
    private MultipartFile multipartFile;

    private Path tempDir;

    private MultipartFileUploader uploader;

    @BeforeEach
    void setUp() throws IOException {
        tempDir = Files.createTempDirectory("uploader-test-");
        uploader = new MultipartFileUploader(storage, tempDir.toString(), "test-upload-",
                Clock.fixed(Instant.parse("2026-09-30T23:59:59Z"), ZoneOffset.UTC));
        when(storage.provider()).thenReturn("s3");
        when(storage.bucketName()).thenReturn("bucket");
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(tempDir);
    }

    private static UploadOptions analyticsLike(DataSize max) {
        return new UploadOptions("in-app-analytics/", true, true, max,
                (original, gzipped) -> gzipped ? StorageFileNames.stripGzipSuffix(
                        StorageFileNames.sanitize(original, "a-", ".json"), ".json", "a-")
                        : StorageFileNames.sanitize(original, "a-", ".json"), "test_upload");
    }

    private static UploadOptions storeAsIs(String name) {
        return new UploadOptions("support-data", false, false, null, (original, gzipped) -> name, "test_upload");
    }

    @Test
    void uploadWritesTempFileUnderDateFolderAndDeletesIt() throws IOException {
        when(multipartFile.getOriginalFilename()).thenReturn("test.txt");
        when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream("Test Content".getBytes()));
        AtomicReference<File> temp = new AtomicReference<>();
        doAnswer(invocation -> {
            File local = invocation.getArgument(0);
            temp.set(local);
            Assertions.assertTrue(local.exists());
            Assertions.assertTrue(local.getAbsolutePath().startsWith(tempDir.toString()));
            Assertions.assertTrue(local.getName().startsWith("test-upload-"));
            return null;
        }).when(storage).put(any(File.class), anyString());

        StoredObject stored = uploader.upload(multipartFile, analyticsLike(DataSize.ofMegabytes(200)));

        Assertions.assertEquals("in-app-analytics/2026/09/30/test.txt", stored.objectKey());
        Assertions.assertEquals(12, stored.sizeBytes());
        Assertions.assertFalse(stored.gzipped());
        Assertions.assertFalse(temp.get().exists());
    }

    @Test
    void uploadInflatesGzipWhenAsked() throws IOException {
        String json = "{\"events\":[{\"name\":\"open\"}]}";
        when(multipartFile.getOriginalFilename()).thenReturn("events.json.gz");
        when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream(gzip(json)));
        AtomicReference<String> content = new AtomicReference<>();
        doAnswer(invocation -> {
            content.set(Files.readString(invocation.<File>getArgument(0).toPath(), StandardCharsets.UTF_8));
            return null;
        }).when(storage).put(any(File.class), anyString());

        StoredObject stored = uploader.upload(multipartFile, analyticsLike(DataSize.ofMegabytes(200)));

        Assertions.assertEquals("in-app-analytics/2026/09/30/events.json", stored.objectKey());
        Assertions.assertEquals(json, content.get());
        Assertions.assertEquals(json.length(), stored.sizeBytes());
        Assertions.assertTrue(stored.gzipped());
    }

    @Test
    void uploadStoresGzipByteForByteWhenNotInflating() throws IOException {
        byte[] gzipBytes = gzip("{\"rows\":1}");
        when(multipartFile.getOriginalFilename()).thenReturn("client-name.gz");
        when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));
        AtomicReference<byte[]> content = new AtomicReference<>();
        doAnswer(invocation -> {
            content.set(Files.readAllBytes(invocation.<File>getArgument(0).toPath()));
            return null;
        }).when(storage).put(any(File.class), anyString());

        StoredObject stored = uploader.upload(multipartFile, storeAsIs("ram_42.zip"));

        verify(storage).put(any(File.class), eq("support-data/ram_42.zip"));
        Assertions.assertArrayEquals(gzipBytes, content.get());
        Assertions.assertEquals(gzipBytes.length, stored.sizeBytes());
        Assertions.assertFalse(stored.gzipped());
    }

    @Test
    void storageFailureIsCode1514AndDeletesTempFile() throws IOException {
        when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream("x".getBytes()));
        doThrow(new RuntimeException("access denied")).when(storage).put(any(File.class), anyString());

        UploadOptions options = storeAsIs("a.zip");
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> uploader.upload(multipartFile, options));

        Assertions.assertEquals(1514, exception.getCode());
        assertTempDirEmpty();
    }

    @Test
    void unreadableUploadIsCode1513() throws IOException {
        when(multipartFile.getInputStream()).thenThrow(new IOException("disk full"));

        UploadOptions options = storeAsIs("a.zip");
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> uploader.upload(multipartFile, options));

        Assertions.assertEquals(1513, exception.getCode());
        verify(storage, never()).put(any(), anyString());
        assertTempDirEmpty();
    }

    @Test
    void corruptGzipIsCode1516() throws IOException {
        byte[] corrupt = {(byte) 0x1f, (byte) 0x8b, 1, 2, 3, 4, 5};
        when(multipartFile.getOriginalFilename()).thenReturn("events.json.gz");
        when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream(corrupt));

        UploadOptions options = analyticsLike(DataSize.ofMegabytes(200));
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> uploader.upload(multipartFile, options));

        Assertions.assertEquals(1516, exception.getCode());
        verify(storage, never()).put(any(), anyString());
        assertTempDirEmpty();
    }

    @Test
    void gzipOverLimitIsCode1517() throws IOException {
        when(multipartFile.getOriginalFilename()).thenReturn("events.json.gz");
        when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream(gzip("x".repeat(1000))));

        UploadOptions options = analyticsLike(DataSize.ofBytes(10));
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> uploader.upload(multipartFile, options));

        Assertions.assertEquals(1517, exception.getCode());
        assertTempDirEmpty();
    }

    @Test
    void midStreamDisconnectIsReadFailureNotInvalidGzip() throws IOException {
        byte[] valid = gzip("{\"events\":[" + "{\"name\":\"open\"},".repeat(2000) + "{}]}");
        when(multipartFile.getOriginalFilename()).thenReturn("events.json.gz");
        when(multipartFile.getInputStream()).thenReturn(disconnectingAfter(valid, valid.length / 2));

        UploadOptions options = analyticsLike(DataSize.ofMegabytes(200));
        SpiceValidation exception = Assertions.assertThrows(SpiceValidation.class,
                () -> uploader.upload(multipartFile, options));

        Assertions.assertEquals(1513, exception.getCode());
        assertTempDirEmpty();
    }

    @Test
    void tinyFilesAreStoredWhenInflating() throws IOException {
        for (byte[] content : new byte[][] {new byte[0], {(byte) 0x1f}}) {
            when(multipartFile.getOriginalFilename()).thenReturn("tiny.json");
            when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream(content));

            StoredObject stored = uploader.upload(multipartFile, analyticsLike(DataSize.ofMegabytes(200)));

            Assertions.assertEquals(content.length, stored.sizeBytes());
        }
    }

    @Test
    void urlDelegatesToStorage() {
        when(storage.url("k")).thenReturn("https://example.com/k");

        Assertions.assertEquals("https://example.com/k", uploader.url("k"));
    }

    private static InputStream disconnectingAfter(byte[] content, int limit) {
        return new InputStream() {
            private int position;

            @Override
            public int read() throws IOException {
                if (position >= limit) {
                    throw new EOFException("client disconnected");
                }
                return content[position++] & 0xff;
            }
        };
    }

    private void assertTempDirEmpty() throws IOException {
        try (var files = Files.list(tempDir)) {
            Assertions.assertEquals(0, files.count());
        }
    }

    private static byte[] gzip(String content) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(out)) {
            gzipOut.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return out.toByteArray();
    }
}
