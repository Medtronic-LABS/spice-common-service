package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.io.File;

/**
 * <p>
 * A bucket in the object storage chosen by {@code STORAGE_PROVIDER} (Amazon S3 or Google Cloud
 * Storage). Implementations only move bytes; logging and error mapping are done by
 * {@link MultipartFileUploader}.
 * </p>
 * <p>
 * Implementations are plain classes, not Spring components: common-service is component-scanned by
 * every service, so each service that uploads files creates its own instance as a bean.
 * </p>
 */
public interface ObjectStorage {

    /**
     * @return the provider name, {@code s3} or {@code gcs}, for logs
     */
    String provider();

    /**
     * @return the configured bucket name, for logs
     */
    String bucketName();

    /**
     * Writes a local file to the bucket under the given key, replacing any object already there.
     *
     * @param file      the local file to upload
     * @param objectKey the full object key, including any folder prefix
     * @throws RuntimeException if the bucket is not configured or the provider call fails
     */
    void put(File file, String objectKey);

    /**
     * Builds the object URL for a key. The object is not made public by this call.
     *
     * @param objectKey the full object key
     * @return the object URL
     */
    String url(String objectKey);
}
