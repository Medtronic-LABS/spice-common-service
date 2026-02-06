package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * Unit tests for SubVillage entity.
 * 
 * @author Created for UHIS-41
 */
class SubVillageTest {

    @Test
    void testDefaultConstructor() {
        SubVillage subVillage = new SubVillage();
        assertNotNull(subVillage);
        assertNull(subVillage.getName());
        assertNull(subVillage.getCode());
        assertNull(subVillage.getType());
        assertNull(subVillage.getVillageId());
        assertNull(subVillage.getCountryId());
        assertNull(subVillage.getDistrictId());
        assertNull(subVillage.getChiefdomId());
    }

    @Test
    void testConstructorWithAllFields() {
        String name = "Test Sub Village";
        String code = "V001";
        String type = "Rural";
        Long villageId = 1L;
        Long countryId = 1L;
        Long districtId = 1L;
        Long chiefdomId = 1L;

        SubVillage subVillage = new SubVillage(name, code, type, villageId, countryId, districtId, chiefdomId);

        assertEquals(name, subVillage.getName());
        assertEquals(code, subVillage.getCode());
        assertEquals(type, subVillage.getType());
        assertEquals(villageId, subVillage.getVillageId());
        assertEquals(countryId, subVillage.getCountryId());
        assertEquals(districtId, subVillage.getDistrictId());
        assertEquals(chiefdomId, subVillage.getChiefdomId());
    }

    @Test
    void testConstructorWithoutCodeAndType() {
        String name = "Test Sub Village";
        Long villageId = 1L;
        Long countryId = 1L;
        Long districtId = 1L;
        Long chiefdomId = 1L;

        SubVillage subVillage = new SubVillage(name, villageId, countryId, districtId, chiefdomId);

        assertEquals(name, subVillage.getName());
        assertEquals(villageId, subVillage.getVillageId());
        assertEquals(countryId, subVillage.getCountryId());
        assertEquals(districtId, subVillage.getDistrictId());
        assertEquals(chiefdomId, subVillage.getChiefdomId());
        assertNull(subVillage.getCode());
        assertNull(subVillage.getType());
    }

    @Test
    void testSubVillageExtendsBaseEntity() {
        SubVillage subVillage = new SubVillage();
        assertTrue(subVillage instanceof BaseEntity);
    }

    @Test
    void testTableNameConstant() {
        assertEquals("sub_village", TableConstants.TABLE_SUB_VILLAGE);
    }

    @Test
    void testSettersAndGetters() {
        SubVillage subVillage = new SubVillage();
        
        subVillage.setName("Test Sub Village");
        subVillage.setCode("V001");
        subVillage.setType("Rural");
        subVillage.setVillageId(1L);
        subVillage.setCountryId(1L);
        subVillage.setDistrictId(1L);
        subVillage.setChiefdomId(1L);

        assertEquals("Test Sub Village", subVillage.getName());
        assertEquals("V001", subVillage.getCode());
        assertEquals("Rural", subVillage.getType());
        assertEquals(1L, subVillage.getVillageId());
        assertEquals(1L, subVillage.getCountryId());
        assertEquals(1L, subVillage.getDistrictId());
        assertEquals(1L, subVillage.getChiefdomId());
    }
}

