package com.mdtlabs.coreplatform.commonservice.common.storage;

import org.springframework.util.unit.DataSize;

/**
 * How {@link MultipartFileUploader} stores one upload.
 *
 * @param folder          folder prefix inside the bucket, may be null or blank
 * @param dateFolders     whether to add {@code YYYY/MM/DD} (UTC upload date) sub-folders
 * @param inflateGzip     whether gzip content (detected by its magic bytes) is inflated before
 *                        storage; when false the file is stored byte for byte as uploaded
 * @param maxInflatedSize cap on the inflated size when {@code inflateGzip} is true; may be null otherwise
 * @param objectNamer     picks the object name from the client filename and whether it was gzip
 * @param logEvent        the {@code event=} value of the success and failure log lines
 */
public record UploadOptions(String folder, boolean dateFolders, boolean inflateGzip, DataSize maxInflatedSize,
                            ObjectNamer objectNamer, String logEvent) {

    /**
     * Picks the object name (no folder) for an upload.
     */
    @FunctionalInterface
    public interface ObjectNamer {

        /**
         * @param originalFilename the client-supplied filename, may be null
         * @param gzipped          whether the upload was gzip and has been inflated
         * @return a safe object name without directory separators
         */
        String name(String originalFilename, boolean gzipped);
    }
}
