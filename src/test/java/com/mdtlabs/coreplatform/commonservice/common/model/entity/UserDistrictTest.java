package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Unit tests for UserDistrict entity (Phase 1: Branch/AM/DM implementation).
 */
class UserDistrictTest {

    @Test
    void testDefaultConstructor() {
        UserDistrict userDistrict = new UserDistrict();
        assertNotNull(userDistrict);
        assertNull(userDistrict.getUserId());
        assertNull(userDistrict.getDistrictId());
    }

    @Test
    void testUserDistrictExtendsTenantBaseEntity() {
        UserDistrict userDistrict = new UserDistrict();
        assertTrue(userDistrict instanceof TenantBaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("user_district", TableConstants.TABLE_USER_DISTRICT);
    }

    @Test
    void testSettersAndGetters() {
        UserDistrict userDistrict = new UserDistrict();
        userDistrict.setUserId(200L);
        userDistrict.setDistrictId(15L);

        assertEquals(200L, userDistrict.getUserId());
        assertEquals(15L, userDistrict.getDistrictId());
    }
}
