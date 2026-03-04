package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UserBranchDTO (Phase 1: Branch/AM/DM implementation).
 */
class UserBranchDTOTest {

    @Test
    void testDefaultConstructor() {
        UserBranchDTO dto = new UserBranchDTO();
        assertNotNull(dto);
        assertNull(dto.getId());
        assertNull(dto.getUserId());
        assertNull(dto.getBranchId());
        assertNull(dto.getBranchName());
        assertNull(dto.getBranchCode());
    }

    @Test
    void testSettersAndGetters() {
        UserBranchDTO dto = new UserBranchDTO();
        dto.setId(1L);
        dto.setUserId(100L);
        dto.setBranchId(5L);
        dto.setBranchName("Dhaka North");
        dto.setBranchCode("BR001");

        assertEquals(1L, dto.getId());
        assertEquals(100L, dto.getUserId());
        assertEquals(5L, dto.getBranchId());
        assertEquals("Dhaka North", dto.getBranchName());
        assertEquals("BR001", dto.getBranchCode());
    }
}
