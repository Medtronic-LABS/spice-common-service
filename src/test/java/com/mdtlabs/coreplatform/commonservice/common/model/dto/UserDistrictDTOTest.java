package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UserDistrictDTO (Phase 1: Branch/AM/DM implementation).
 */
class UserDistrictDTOTest {

    @Test
    void testDefaultConstructor() {
        UserDistrictDTO dto = new UserDistrictDTO();
        assertNotNull(dto);
        assertNull(dto.getId());
        assertNull(dto.getUserId());
        assertNull(dto.getDistrictId());
        assertNull(dto.getDistrictName());
    }

    @Test
    void testSettersAndGetters() {
        UserDistrictDTO dto = new UserDistrictDTO();
        dto.setId(1L);
        dto.setUserId(200L);
        dto.setDistrictId(15L);
        dto.setDistrictName("Dhaka");

        assertEquals(1L, dto.getId());
        assertEquals(200L, dto.getUserId());
        assertEquals(15L, dto.getDistrictId());
        assertEquals("Dhaka", dto.getDistrictName());
    }
}
