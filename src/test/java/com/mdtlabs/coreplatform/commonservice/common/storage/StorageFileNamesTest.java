package com.mdtlabs.coreplatform.commonservice.common.storage;

import java.time.LocalDate;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class StorageFileNamesTest {

    private static final String PREFIX = "upload-";

    private static final String EXT = ".json";

    @Test
    void cleanReplacesUnsafeCharactersOnly() {
        Assertions.assertEquals("ram_kumar", StorageFileNames.clean("ram kumar"));
        Assertions.assertEquals("a.b_c-d", StorageFileNames.clean("a.b_c-d"));
        Assertions.assertEquals(".._etc_passwd", StorageFileNames.clean("../etc/passwd"));
        Assertions.assertEquals("user_example.com", StorageFileNames.clean("user@example.com"));
        Assertions.assertEquals("", StorageFileNames.clean(null));
    }

    @Test
    void sanitizeKeepsSimpleBasename() {
        Assertions.assertEquals("events.json", StorageFileNames.sanitize("events.json", PREFIX, EXT));
    }

    @Test
    void sanitizeStripsPathTraversal() {
        Assertions.assertEquals("evil.txt", StorageFileNames.sanitize("../evil.txt", PREFIX, EXT));
        Assertions.assertEquals("passwd", StorageFileNames.sanitize("../../etc/passwd", PREFIX, EXT));
        Assertions.assertEquals("bar.json", StorageFileNames.sanitize("nested/dir/bar.json", PREFIX, EXT));
    }

    @Test
    void sanitizeFallsBackToGeneratedName() {
        Assertions.assertTrue(StorageFileNames.sanitize(null, PREFIX, ".zip").matches("upload-[0-9a-fA-F-]+\\.zip"));
        Assertions.assertTrue(StorageFileNames.sanitize("..", PREFIX, EXT).matches("upload-[0-9a-fA-F-]+\\.json"));
    }

    @Test
    void objectPathJoinsFolderAndName() {
        Assertions.assertEquals("support-data/a.zip", StorageFileNames.objectPath("support-data/", "a.zip"));
        Assertions.assertEquals("support-data/a.zip", StorageFileNames.objectPath("support-data", "a.zip"));
        Assertions.assertEquals("a.zip", StorageFileNames.objectPath(null, "a.zip"));
    }

    @Test
    void objectPathWithDateAddsZeroPaddedDateFolders() {
        Assertions.assertEquals("f/2027/01/05/a.json",
                StorageFileNames.objectPath("f", LocalDate.of(2027, 1, 5), "a.json"));
        Assertions.assertEquals("2026/02/09/a.json",
                StorageFileNames.objectPath(" ", LocalDate.of(2026, 2, 9), "a.json"));
    }

    @Test
    void stripGzipSuffixUsesGivenDefaults() {
        Assertions.assertEquals("events.json", StorageFileNames.stripGzipSuffix("events.json.GZ", EXT, PREFIX));
        Assertions.assertEquals("events.txt", StorageFileNames.stripGzipSuffix("events.gz", ".txt", PREFIX));
        Assertions.assertEquals("events.json", StorageFileNames.stripGzipSuffix("events.json", EXT, PREFIX));
        Assertions.assertTrue(StorageFileNames.stripGzipSuffix(".gz", EXT, PREFIX).startsWith(PREFIX));
    }
}
