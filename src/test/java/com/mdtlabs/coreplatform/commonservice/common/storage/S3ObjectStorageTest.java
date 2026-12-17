package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.PutObjectRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class S3ObjectStorageTest {

    @Mock
    private AmazonS3 s3Client;

    private File file;

    @BeforeEach
    void setUp() throws IOException {
        file = Files.createTempFile("storage-test-", ".bin").toFile();
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(file.toPath());
    }

    @Test
    void putWritesObjectToBucketUnderKey() {
        S3ObjectStorage storage = new S3ObjectStorage(s3Client, "bucket");

        storage.put(file, "support-data/ram_1.zip");

        ArgumentCaptor<PutObjectRequest> captor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(captor.capture());
        Assertions.assertEquals("bucket", captor.getValue().getBucketName());
        Assertions.assertEquals("support-data/ram_1.zip", captor.getValue().getKey());
        Assertions.assertEquals(file, captor.getValue().getFile());
        Assertions.assertEquals("s3", storage.provider());
        Assertions.assertEquals("bucket", storage.bucketName());
    }

    @Test
    void urlComesFromClient() throws IOException {
        when(s3Client.getUrl("bucket", "k")).thenReturn(URI.create("https://bucket.s3.amazonaws.com/k").toURL());

        Assertions.assertEquals("https://bucket.s3.amazonaws.com/k", new S3ObjectStorage(s3Client, "bucket").url("k"));
    }

    @Test
    void putThrowsWhenBucketMissing() {
        S3ObjectStorage storage = new S3ObjectStorage(s3Client, "");

        Assertions.assertThrows(IllegalStateException.class, () -> storage.put(file, "k"));
        verify(s3Client, never()).putObject(any(PutObjectRequest.class));
    }

    @Test
    void putPropagatesProviderFailure() {
        when(s3Client.putObject(any(PutObjectRequest.class))).thenThrow(new RuntimeException("access denied"));

        S3ObjectStorage storage = new S3ObjectStorage(s3Client, "bucket");
        Assertions.assertThrows(RuntimeException.class, () -> storage.put(file, "k"));
    }
}
