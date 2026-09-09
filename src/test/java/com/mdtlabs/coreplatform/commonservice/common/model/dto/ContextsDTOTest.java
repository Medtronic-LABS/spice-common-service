package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ContextsDTOTest {

    @Test
    void constructor_leavesInternalAssertionNull() {
        UserContextDTO userDetail = new UserContextDTO();
        ContextsDTO contextsDTO = new ContextsDTO(userDetail, "tenants");

        assertEquals(userDetail, contextsDTO.getUserDetail());
        assertEquals("tenants", contextsDTO.getTenants());
        assertNull(contextsDTO.getInternalAssertion());
    }

    @Test
    void setInternalAssertion_roundTrips() {
        ContextsDTO contextsDTO = new ContextsDTO(new UserContextDTO(), null);

        contextsDTO.setInternalAssertion("signed-assertion");

        assertEquals("signed-assertion", contextsDTO.getInternalAssertion());
    }
}
