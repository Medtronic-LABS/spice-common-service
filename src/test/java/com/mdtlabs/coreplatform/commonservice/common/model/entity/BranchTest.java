package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Unit tests for Branch entity (Phase 1: Branch/AM/DM implementation).
 */
class BranchTest {

    @Test
    void testDefaultConstructor() {
        Branch branch = new Branch();
        assertNotNull(branch);
        assertNull(branch.getName());
        assertNull(branch.getCode());
        assertNull(branch.getCurrentAccountCode());
        assertNull(branch.getDistrictId());
        assertNull(branch.getChiefdomId());
        assertEquals(0, branch.getSkPositionCount());
        assertEquals(0, branch.getSsPositionCount());
        assertEquals(0, branch.getPoPositionCount());
        assertEquals(0, branch.getFoPositionCount());
    }

    @Test
    void testBranchExtendsTenantBaseEntity() {
        Branch branch = new Branch();
        assertTrue(branch instanceof TenantBaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("branch", TableConstants.TABLE_BRANCH);
    }

    @Test
    void testSettersAndGetters() {
        Branch branch = new Branch();
        branch.setName("Dhaka North");
        branch.setCode("BR001");
        branch.setCurrentAccountCode("ACC001");
        branch.setDistrictId(10L);
        branch.setChiefdomId(100L);
        branch.setSkPositionCount(5);
        branch.setSsPositionCount(20);
        branch.setPoPositionCount(2);
        branch.setFoPositionCount(3);

        assertEquals("Dhaka North", branch.getName());
        assertEquals("BR001", branch.getCode());
        assertEquals("ACC001", branch.getCurrentAccountCode());
        assertEquals(10L, branch.getDistrictId());
        assertEquals(100L, branch.getChiefdomId());
        assertEquals(5, branch.getSkPositionCount());
        assertEquals(20, branch.getSsPositionCount());
        assertEquals(2, branch.getPoPositionCount());
        assertEquals(3, branch.getFoPositionCount());
    }
}
