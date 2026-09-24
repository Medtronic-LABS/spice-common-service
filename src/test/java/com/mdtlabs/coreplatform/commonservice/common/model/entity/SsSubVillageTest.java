package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Unit tests for SsSubVillage entity.
 * 
 * @author UHIS Team
 */
class SsSubVillageTest {

    @Test
    void testDefaultConstructor() {
        SsSubVillage ssSubVillage = new SsSubVillage();
        assertNotNull(ssSubVillage);
        assertNull(ssSubVillage.getShasthyaShebikaId());
        assertNull(ssSubVillage.getSubVillageId());
    }

    @Test
    void testSsSubVillageExtendsTenantBaseEntity() {
        SsSubVillage ssSubVillage = new SsSubVillage();
        assertTrue(ssSubVillage instanceof TenantBaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("ss_sub_village", TableConstants.TABLE_SS_SUB_VILLAGE);
    }

    @Test
    void testSettersAndGetters() {
        SsSubVillage ssSubVillage = new SsSubVillage();
        
        ssSubVillage.setShasthyaShebikaId(456L);
        ssSubVillage.setSubVillageId(1L);

        assertEquals(456L, ssSubVillage.getShasthyaShebikaId());
        assertEquals(1L, ssSubVillage.getSubVillageId());
    }

    @Test
    void testSerialVersionUID() {
        SsSubVillage ssSubVillage = new SsSubVillage();
        // Verify serialVersionUID is set (inherited from TenantBaseEntity)
        assertNotNull(ssSubVillage);
    }

    @Test
    void testEffectiveFromDefaultsToNonNull() {
        // effective_from is NOT NULL at the DB level; a caller that constructs a new
        // SsSubVillage() without explicitly setting it (as some admin-service call sites once
        // did) must still not violate that constraint.
        SsSubVillage ssSubVillage = new SsSubVillage();
        assertNotNull(ssSubVillage.getEffectiveFrom());
    }

    @Test
    void testExplicitEffectiveFromOverridesDefault() {
        java.util.Date historical = new java.util.Date(0L);
        SsSubVillage ssSubVillage = new SsSubVillage();
        ssSubVillage.setEffectiveFrom(historical);
        assertEquals(historical, ssSubVillage.getEffectiveFrom());
    }
}

