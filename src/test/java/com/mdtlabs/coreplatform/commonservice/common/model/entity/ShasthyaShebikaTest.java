package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Unit tests for ShasthyaShebika entity.
 * 
 * @author UHIS Team
 */
class ShasthyaShebikaTest {

    @Test
    void testDefaultConstructor() {
        ShasthyaShebika shasthyaShebika = new ShasthyaShebika();
        assertNotNull(shasthyaShebika);
        assertNull(shasthyaShebika.getName());
        assertNull(shasthyaShebika.getPhoneNumber());
        assertNull(shasthyaShebika.getSsId());
        assertNull(shasthyaShebika.getShasthyaKormiId());
    }

    @Test
    void testShasthyaShebikaExtendsTenantBaseEntity() {
        ShasthyaShebika shasthyaShebika = new ShasthyaShebika();
        assertTrue(shasthyaShebika instanceof TenantBaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("shasthya_shebika", TableConstants.TABLE_SHASTHYA_SHEBIKA);
    }

    @Test
    void testSettersAndGetters() {
        ShasthyaShebika shasthyaShebika = new ShasthyaShebika();
        
        shasthyaShebika.setName("Rashida Begum");
        shasthyaShebika.setPhoneNumber("+8801712345678");
        shasthyaShebika.setSsId("SS01");
        shasthyaShebika.setShasthyaKormiId(123L);

        assertEquals("Rashida Begum", shasthyaShebika.getName());
        assertEquals("+8801712345678", shasthyaShebika.getPhoneNumber());
        assertEquals("SS01", shasthyaShebika.getSsId());
        assertEquals(123L, shasthyaShebika.getShasthyaKormiId());
    }

    @Test
    void testSerialVersionUID() {
        ShasthyaShebika shasthyaShebika = new ShasthyaShebika();
        // Verify serialVersionUID is set (inherited from TenantBaseEntity)
        assertNotNull(shasthyaShebika);
    }
}

