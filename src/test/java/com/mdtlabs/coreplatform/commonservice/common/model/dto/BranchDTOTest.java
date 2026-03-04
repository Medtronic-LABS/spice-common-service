package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BranchDTO (Phase 1: Branch/AM/DM implementation).
 */
class BranchDTOTest {

    @Test
    void testDefaultConstructor() {
        BranchDTO dto = new BranchDTO();
        assertNotNull(dto);
        assertNull(dto.getId());
        assertNull(dto.getName());
        assertNull(dto.getCode());
        assertNull(dto.getCurrentAccountCode());
        assertNull(dto.getDistrictId());
        assertNull(dto.getDistrictName());
        assertNull(dto.getChiefdomId());
        assertNull(dto.getChiefdomName());
        assertNull(dto.getSkPositionCount());
        assertNull(dto.getSsPositionCount());
        assertNull(dto.getPoPositionCount());
        assertNull(dto.getFoPositionCount());
        assertNull(dto.getIsActive());
    }

    @Test
    void testSettersAndGetters() {
        BranchDTO dto = new BranchDTO();
        dto.setId(1L);
        dto.setName("Dhaka North");
        dto.setCode("BR001");
        dto.setCurrentAccountCode("ACC001");
        dto.setDistrictId(10L);
        dto.setDistrictName("Dhaka");
        dto.setChiefdomId(100L);
        dto.setChiefdomName("Upazila A");
        dto.setSkPositionCount(5);
        dto.setSsPositionCount(20);
        dto.setPoPositionCount(2);
        dto.setFoPositionCount(3);
        dto.setIsActive(true);

        assertEquals(1L, dto.getId());
        assertEquals("Dhaka North", dto.getName());
        assertEquals("BR001", dto.getCode());
        assertEquals("ACC001", dto.getCurrentAccountCode());
        assertEquals(10L, dto.getDistrictId());
        assertEquals("Dhaka", dto.getDistrictName());
        assertEquals(100L, dto.getChiefdomId());
        assertEquals("Upazila A", dto.getChiefdomName());
        assertEquals(5, dto.getSkPositionCount());
        assertEquals(20, dto.getSsPositionCount());
        assertEquals(2, dto.getPoPositionCount());
        assertEquals(3, dto.getFoPositionCount());
        assertTrue(dto.getIsActive());
    }
}
