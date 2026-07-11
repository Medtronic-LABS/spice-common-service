package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SubVillageDTO.
 * 
 * @author Created for UHIS-41
 */
class SubVillageDTOTest {

    @Test
    void testDefaultConstructor() {
        SubVillageDTO dto = new SubVillageDTO();
        assertNotNull(dto);
        assertNull(dto.getId());
        assertNull(dto.getName());
        assertNull(dto.getCode());
        assertNull(dto.getType());
        assertNull(dto.getVillageId());
        assertNull(dto.getCountryId());
        assertNull(dto.getDistrictId());
        assertNull(dto.getChiefdomId());
        assertNull(dto.getChiefdomCode());
        assertNull(dto.getDistrictCode());
    }

    @Test
    void testConstructorWithIdNameAndVillageId() {
        Long id = 1L;
        String name = "Test Sub Village";
        Long villageId = 1L;

        SubVillageDTO dto = new SubVillageDTO(id, name, villageId);

        assertEquals(id, dto.getId());
        assertEquals(name, dto.getName());
        assertEquals(villageId, dto.getVillageId());
    }

    @Test
    void testSettersAndGetters() {
        SubVillageDTO dto = new SubVillageDTO();

        dto.setId(1L);
        dto.setName("Test Sub Village");
        dto.setCode("V001");
        dto.setType("Rural");
        dto.setVillageId(1L);
        dto.setCountryId(1L);
        dto.setDistrictId(1L);
        dto.setChiefdomId(1L);
        dto.setChiefdomCode("CH001");
        dto.setDistrictCode("DT001");
        dto.setAssignedShasthyaShebikaIsActive(true);

        assertEquals(1L, dto.getId());
        assertEquals("Test Sub Village", dto.getName());
        assertEquals("V001", dto.getCode());
        assertEquals("Rural", dto.getType());
        assertEquals(1L, dto.getVillageId());
        assertEquals(1L, dto.getCountryId());
        assertEquals(1L, dto.getDistrictId());
        assertEquals(1L, dto.getChiefdomId());
        assertEquals("CH001", dto.getChiefdomCode());
        assertEquals("DT001", dto.getDistrictCode());
        assertTrue(dto.getAssignedShasthyaShebikaIsActive());
    }

    @Test
    void testNoSequenceFields() {
        SubVillageDTO dto = new SubVillageDTO();
        
        // Verify that memberSequence and householdSequence fields are NOT present
        // This test ensures the DTO doesn't accidentally include sequence fields
        assertFalse(hasField(dto, "memberSequence"));
        assertFalse(hasField(dto, "householdSequence"));
        assertFalse(hasField(dto, "healthFacilityId"));
    }

    @Test
    void testHasVillageIdField() {
        SubVillageDTO dto = new SubVillageDTO();
        dto.setVillageId(1L);
        assertEquals(1L, dto.getVillageId());
    }

    private boolean hasField(Object obj, String fieldName) {
        try {
            obj.getClass().getDeclaredField(fieldName);
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}

