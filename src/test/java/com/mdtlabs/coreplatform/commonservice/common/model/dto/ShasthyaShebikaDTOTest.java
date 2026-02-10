package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for ShasthyaShebikaDTO.
 * 
 * @author UHIS Team
 */
class ShasthyaShebikaDTOTest {

    @Test
    void testDefaultConstructor() {
        ShasthyaShebikaDTO dto = new ShasthyaShebikaDTO();
        assertNotNull(dto);
        assertNull(dto.getId());
        assertNull(dto.getName());
        assertNull(dto.getPhoneNumber());
        assertNull(dto.getSsId());
        assertNull(dto.getShasthyaKormiId());
        assertNull(dto.getShasthyaKormiName());
        assertNull(dto.getSubVillages());
    }

    @Test
    void testSettersAndGetters() {
        ShasthyaShebikaDTO dto = new ShasthyaShebikaDTO();
        
        dto.setId(456L);
        dto.setName("Rashida Begum");
        dto.setPhoneNumber("+8801712345678");
        dto.setSsId("SS01");
        dto.setShasthyaKormiId(123L);
        dto.setShasthyaKormiName("John Doe");
        
        List<SubVillageDTO> subVillages = new ArrayList<>();
        SubVillageDTO subVillage1 = new SubVillageDTO();
        subVillage1.setId(1L);
        subVillage1.setName("Sub Village 1");
        subVillages.add(subVillage1);
        dto.setSubVillages(subVillages);

        assertEquals(456L, dto.getId());
        assertEquals("Rashida Begum", dto.getName());
        assertEquals("+8801712345678", dto.getPhoneNumber());
        assertEquals("SS01", dto.getSsId());
        assertEquals(123L, dto.getShasthyaKormiId());
        assertEquals("John Doe", dto.getShasthyaKormiName());
        assertNotNull(dto.getSubVillages());
        assertEquals(1, dto.getSubVillages().size());
        assertEquals(1L, dto.getSubVillages().get(0).getId());
    }

    @Test
    void testOptionalFields() {
        ShasthyaShebikaDTO dto = new ShasthyaShebikaDTO();
        dto.setName("Rashida Begum");
        dto.setSsId("SS01");
        // phoneNumber, shasthyaKormiName, and subVillages are optional
        dto.setPhoneNumber(null);
        dto.setShasthyaKormiName(null);
        dto.setSubVillages(null);

        assertNull(dto.getPhoneNumber());
        assertNull(dto.getShasthyaKormiName());
        assertNull(dto.getSubVillages());
    }
}

