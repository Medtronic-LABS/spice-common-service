package com.mdtlabs.coreplatform.commonservice.common.storage;

/**
 * The result of a successful {@link MultipartFileUploader#upload}.
 *
 * @param objectKey the full object key in the bucket
 * @param sizeBytes the size of the stored object
 * @param gzipped   whether the upload was gzip and was inflated before storage
 */
public record StoredObject(String objectKey, long sizeBytes, boolean gzipped) {
}
