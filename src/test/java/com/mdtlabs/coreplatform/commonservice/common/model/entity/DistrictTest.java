package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for District entity, including divisionId (Phase 1: Division entity and region upload design).
 */
class DistrictTest {

    @Test
    void testDefaultConstructor() {
        District district = new District();
        assertNotNull(district);
        assertNull(district.getName());
        assertNull(district.getCode());
        assertNull(district.getCountryId());
        assertNull(district.getDivisionId());
        assertNull(district.getTenantId());
    }

    @Test
    void testConstructorWithNameCodeCountryDivisionTenant() {
        String name = "Dhaka";
        String code = "DHK";
        Long countryId = 1L;
        Long divisionId = 2L;
        Long tenantId = 10L;
        District district = new District(name, code, countryId, divisionId, tenantId);
        assertEquals(name, district.getName());
        assertEquals(code, district.getCode());
        assertEquals(countryId, district.getCountryId());
        assertEquals(divisionId, district.getDivisionId());
        assertEquals(tenantId, district.getTenantId());
    }

    @Test
    void testConstructorWithNameCountryDivisionTenant() {
        String name = "Chittagong";
        Long countryId = 1L;
        Long divisionId = 3L;
        Long tenantId = 10L;
        District district = new District(name, countryId, divisionId, tenantId);
        assertEquals(name, district.getName());
        assertEquals(countryId, district.getCountryId());
        assertEquals(divisionId, district.getDivisionId());
        assertEquals(tenantId, district.getTenantId());
    }

    @Test
    void testConstructorWithoutDivisionId() {
        District district = new District("District", "D01", 1L, 10L);
        assertNull(district.getDivisionId());
        assertEquals(1L, district.getCountryId());
    }

    @Test
    void testDistrictExtendsBaseEntity() {
        District district = new District();
        assertTrue(district instanceof BaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("district", TableConstants.TABLE_DISTRICT);
    }

    @Test
    void testDivisionIdSetterAndGetter() {
        District district = new District();
        district.setName("Test District");
        district.setCountryId(1L);
        district.setDivisionId(5L);

        assertEquals(5L, district.getDivisionId());
        district.setDivisionId(null);
        assertNull(district.getDivisionId());
    }
}
