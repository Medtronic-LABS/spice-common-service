package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class GcsObjectStorageTest {

    @Mock
    private Storage storage;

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
    void putCreatesBlobUnderKey() throws IOException {
        doReturn(mock(Blob.class)).when(storage).createFrom(any(BlobInfo.class), any(Path.class));
        GcsObjectStorage gcs = new GcsObjectStorage(storage, "gcs-bucket");

        gcs.put(file, "in-app-analytics/2026/09/30/events.json");

        ArgumentCaptor<BlobInfo> captor = ArgumentCaptor.forClass(BlobInfo.class);
        verify(storage).createFrom(captor.capture(), any(Path.class));
        Assertions.assertEquals("gcs-bucket", captor.getValue().getBucket());
        Assertions.assertEquals("in-app-analytics/2026/09/30/events.json", captor.getValue().getName());
        Assertions.assertEquals("gcs", gcs.provider());
    }

    @Test
    void urlUsesPublicStorageHost() {
        Assertions.assertEquals("https://storage.googleapis.com/gcs-bucket/a/b.json",
                new GcsObjectStorage(storage, "gcs-bucket").url("a/b.json"));
    }

    @Test
    void putThrowsWhenBucketMissing() {
        GcsObjectStorage gcs = new GcsObjectStorage(storage, " ");

        Assertions.assertThrows(IllegalStateException.class, () -> gcs.put(file, "k"));
        verifyNoInteractions(storage);
    }

    @Test
    void putWrapsProviderIoFailure() throws IOException {
        doThrow(new IOException("permission denied")).when(storage).createFrom(any(BlobInfo.class), any(Path.class));

        GcsObjectStorage gcs = new GcsObjectStorage(storage, "gcs-bucket");
        Assertions.assertThrows(UncheckedIOException.class, () -> gcs.put(file, "k"));
    }
}
