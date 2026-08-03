package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Unit tests for UserDivision entity.
 */
class UserDivisionTest {

    @Test
    void testDefaultConstructor() {
        UserDivision userDivision = new UserDivision();
        assertNotNull(userDivision);
        assertNull(userDivision.getUserId());
        assertNull(userDivision.getDivisionId());
    }

    @Test
    void testUserDivisionExtendsTenantBaseEntity() {
        UserDivision userDivision = new UserDivision();
        assertTrue(userDivision instanceof TenantBaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("user_division", TableConstants.TABLE_USER_DIVISION);
    }

    @Test
    void testSettersAndGetters() {
        UserDivision userDivision = new UserDivision();
        userDivision.setUserId(200L);
        userDivision.setDivisionId(15L);

        assertEquals(200L, userDivision.getUserId());
        assertEquals(15L, userDivision.getDivisionId());
    }
}
