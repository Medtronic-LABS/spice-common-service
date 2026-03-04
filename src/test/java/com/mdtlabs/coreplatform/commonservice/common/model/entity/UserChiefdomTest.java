package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Unit tests for UserChiefdom entity (Phase 1: Branch/AM/DM implementation).
 */
class UserChiefdomTest {

    @Test
    void testDefaultConstructor() {
        UserChiefdom userChiefdom = new UserChiefdom();
        assertNotNull(userChiefdom);
        assertNull(userChiefdom.getUserId());
        assertNull(userChiefdom.getChiefdomId());
    }

    @Test
    void testUserChiefdomExtendsTenantBaseEntity() {
        UserChiefdom userChiefdom = new UserChiefdom();
        assertTrue(userChiefdom instanceof TenantBaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("user_chiefdom", TableConstants.TABLE_USER_CHIEFDOM);
    }

    @Test
    void testSettersAndGetters() {
        UserChiefdom userChiefdom = new UserChiefdom();
        userChiefdom.setUserId(100L);
        userChiefdom.setChiefdomId(10L);

        assertEquals(100L, userChiefdom.getUserId());
        assertEquals(10L, userChiefdom.getChiefdomId());
    }
}
