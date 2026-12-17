package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.io.File;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.PutObjectRequest;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

/**
 * {@link ObjectStorage} backed by Amazon S3.
 */
public class S3ObjectStorage implements ObjectStorage {

    private final AmazonS3 s3Client;

    private final String bucketName;

    public S3ObjectStorage(AmazonS3 s3Client, String bucketName) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String provider() {
        return Constants.STORAGE_PROVIDER_S3;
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
            throw new IllegalStateException("Object storage bucket is not configured for s3");
        }
        s3Client.putObject(new PutObjectRequest(bucketName, objectKey, file));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String url(String objectKey) {
        return s3Client.getUrl(bucketName, objectKey).toString();
    }
}
