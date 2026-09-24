package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Unit tests for ShasthyaShebikaAssignmentDTO.
 * 
 * @author UHIS Team
 */
class ShasthyaShebikaAssignmentDTOTest {

    @Test
    void testDefaultConstructor() {
        ShasthyaShebikaAssignmentDTO dto = new ShasthyaShebikaAssignmentDTO();
        assertNotNull(dto);
        assertNull(dto.getName());
        assertNull(dto.getPhoneNumber());
        assertNull(dto.getSsId());
        assertNull(dto.getShasthyaKormiId());
        assertNull(dto.getSubVillageIds());
    }

    @Test
    void testSettersAndGetters() {
        ShasthyaShebikaAssignmentDTO dto = new ShasthyaShebikaAssignmentDTO();
        
        dto.setName("Rashida Begum");
        dto.setPhoneNumber("+8801712345678");
        dto.setSsId("SS01");
        dto.setShasthyaKormiId(123L);
        
        List<Long> subVillageIds = new ArrayList<>();
        subVillageIds.add(1L);
        subVillageIds.add(2L);
        subVillageIds.add(3L);
        dto.setSubVillageIds(subVillageIds);

        assertEquals("Rashida Begum", dto.getName());
        assertEquals("+8801712345678", dto.getPhoneNumber());
        assertEquals("SS01", dto.getSsId());
        assertEquals(123L, dto.getShasthyaKormiId());
        assertNotNull(dto.getSubVillageIds());
        assertEquals(3, dto.getSubVillageIds().size());
        assertEquals(1L, dto.getSubVillageIds().get(0));
    }

    @Test
    void testOptionalFields() {
        ShasthyaShebikaAssignmentDTO dto = new ShasthyaShebikaAssignmentDTO();
        dto.setName("Rashida Begum");
        dto.setSsId("SS01");
        dto.setShasthyaKormiId(123L);
        // phoneNumber and subVillageIds are optional
        dto.setPhoneNumber(null);
        dto.setSubVillageIds(null);

        assertNull(dto.getPhoneNumber());
        assertNull(dto.getSubVillageIds());
    }

    @Test
    void testSubVillageIdsList() {
        ShasthyaShebikaAssignmentDTO dto = new ShasthyaShebikaAssignmentDTO();
        dto.setName("Rashida Begum");
        dto.setSsId("SS01");
        dto.setShasthyaKormiId(123L);
        
        List<Long> subVillageIds = new ArrayList<>();
        subVillageIds.add(1L);
        subVillageIds.add(2L);
        dto.setSubVillageIds(subVillageIds);

        assertNotNull(dto.getSubVillageIds());
        assertEquals(2, dto.getSubVillageIds().size());
        assertTrue(dto.getSubVillageIds().contains(1L));
        assertTrue(dto.getSubVillageIds().contains(2L));
    }

    @Test
    void testIsActiveDefaultsToNullMeaningUnspecified() {
        // Unlike UserRequestDTO.isActive, this field's null default is intentional: null means
        // "the update request didn't touch the active flag at all", distinct from an explicit
        // true or false (see the field's own Javadoc, "used on update").
        ShasthyaShebikaAssignmentDTO dto = new ShasthyaShebikaAssignmentDTO();
        assertNull(dto.getIsActive());
    }

    @Test
    void testEffectiveDatesSetAndGet() {
        ShasthyaShebikaAssignmentDTO dto = new ShasthyaShebikaAssignmentDTO();
        Date from = new Date(0L);
        Date to = new Date();

        dto.setEffectiveFrom(from);
        dto.setEffectiveTo(to);

        assertEquals(from, dto.getEffectiveFrom());
        assertEquals(to, dto.getEffectiveTo());
    }
}

