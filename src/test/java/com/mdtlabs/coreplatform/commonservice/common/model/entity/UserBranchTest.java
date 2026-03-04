package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Unit tests for UserBranch entity (Phase 1: Branch/AM/DM implementation).
 */
class UserBranchTest {

    @Test
    void testDefaultConstructor() {
        UserBranch userBranch = new UserBranch();
        assertNotNull(userBranch);
        assertNull(userBranch.getUserId());
        assertNull(userBranch.getBranchId());
    }

    @Test
    void testUserBranchExtendsTenantBaseEntity() {
        UserBranch userBranch = new UserBranch();
        assertTrue(userBranch instanceof TenantBaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("user_branch", TableConstants.TABLE_USER_BRANCH);
    }

    @Test
    void testSettersAndGetters() {
        UserBranch userBranch = new UserBranch();
        userBranch.setUserId(100L);
        userBranch.setBranchId(5L);

        assertEquals(100L, userBranch.getUserId());
        assertEquals(5L, userBranch.getBranchId());
    }
}
