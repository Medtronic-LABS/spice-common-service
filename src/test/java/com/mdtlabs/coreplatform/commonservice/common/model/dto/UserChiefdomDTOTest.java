package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UserChiefdomDTO (Phase 1: Branch/AM/DM implementation).
 */
class UserChiefdomDTOTest {

    @Test
    void testDefaultConstructor() {
        UserChiefdomDTO dto = new UserChiefdomDTO();
        assertNotNull(dto);
        assertNull(dto.getId());
        assertNull(dto.getUserId());
        assertNull(dto.getChiefdomId());
        assertNull(dto.getChiefdomName());
    }

    @Test
    void testSettersAndGetters() {
        UserChiefdomDTO dto = new UserChiefdomDTO();
        dto.setId(1L);
        dto.setUserId(100L);
        dto.setChiefdomId(10L);
        dto.setChiefdomName("Mathora");

        assertEquals(1L, dto.getId());
        assertEquals(100L, dto.getUserId());
        assertEquals(10L, dto.getChiefdomId());
        assertEquals("Mathora", dto.getChiefdomName());
    }
}
