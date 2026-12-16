package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

/**
 * {@link ObjectStorage} backed by Google Cloud Storage, using Application Default Credentials
 * ({@code GOOGLE_APPLICATION_CREDENTIALS} or workload identity).
 */
public class GcsObjectStorage implements ObjectStorage {

    private final Storage storage;

    private final String bucketName;

    public GcsObjectStorage(Storage storage, String bucketName) {
        this.storage = storage;
        this.bucketName = bucketName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String provider() {
        return Constants.STORAGE_PROVIDER_GCS;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String bucketName() {
        return bucketName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void put(File file, String objectKey) {
        if (bucketName == null || bucketName.isBlank()) {
            throw new IllegalStateException("Object storage bucket is not configured for gcs");
        }
        BlobInfo blobInfo = BlobInfo.newBuilder(BlobId.of(bucketName, objectKey)).build();
        try {
            storage.createFrom(blobInfo, file.toPath());
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String url(String objectKey) {
        return Constants.GCS_PUBLIC_URL_PREFIX + bucketName + "/" + objectKey;
    }
}
