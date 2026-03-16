package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Division entity (Phase 1: Division entity and region upload design).
 */
class DivisionTest {

    @Test
    void testDefaultConstructor() {
        Division division = new Division();
        assertNotNull(division);
        assertNull(division.getName());
        assertNull(division.getCode());
        assertNull(division.getCountryId());
        assertNull(division.getTenantId());
    }

    @Test
    void testConstructorWithName() {
        String name = "Dhaka";
        Division division = new Division(name);
        assertEquals(name, division.getName());
        assertNull(division.getCode());
        assertNull(division.getCountryId());
    }

    @Test
    void testConstructorWithNameCodeCountryTenant() {
        String name = "Dhaka";
        String code = "DHK";
        Long countryId = 1L;
        Long tenantId = 10L;
        Division division = new Division(name, code, countryId, tenantId);
        assertEquals(name, division.getName());
        assertEquals(code, division.getCode());
        assertEquals(countryId, division.getCountryId());
        assertEquals(tenantId, division.getTenantId());
    }

    @Test
    void testConstructorWithNameCountryTenant() {
        String name = "Chittagong";
        Long countryId = 1L;
        Long tenantId = 10L;
        Division division = new Division(name, countryId, tenantId);
        assertEquals(name, division.getName());
        assertEquals(countryId, division.getCountryId());
        assertEquals(tenantId, division.getTenantId());
        assertNull(division.getCode());
    }

    @Test
    void testDivisionExtendsBaseEntity() {
        Division division = new Division();
        assertTrue(division instanceof BaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("division", TableConstants.TABLE_DIVISION);
    }

    @Test
    void testSettersAndGetters() {
        Division division = new Division();
        division.setName("Rajshahi");
        division.setCode("RAJ");
        division.setCountryId(1L);
        division.setTenantId(5L);

        assertEquals("Rajshahi", division.getName());
        assertEquals("RAJ", division.getCode());
        assertEquals(1L, division.getCountryId());
        assertEquals(5L, division.getTenantId());
    }

    @Test
    void testEqualsAndHashCode() {
        Division a = new Division("Dhaka", "DHK", 1L, 10L);
        Division b = new Division("Dhaka", "DHK", 1L, 10L);
        a.setId(1L);
        b.setId(1L);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
