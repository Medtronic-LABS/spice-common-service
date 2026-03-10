package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;

/**
 * Unit tests for BranchListRequestDTO (Phase 1: Branch/AM/DM implementation; Phase 3: list filters).
 */
class BranchListRequestDTOTest {

    @Test
    void testDefaultConstructor() {
        BranchListRequestDTO dto = new BranchListRequestDTO();
        assertNotNull(dto);
        assertTrue(dto instanceof PaginateDTO);
    }

    @Test
    void testInheritsPaginateDTOFields() {
        BranchListRequestDTO dto = new BranchListRequestDTO();
        dto.setSearchTerm("BR001");
        dto.setLimit(10);
        dto.setSkip(0);

        assertEquals("BR001", dto.getSearchTerm());
        assertEquals(10, dto.getLimit());
        assertEquals(0, dto.getSkip());
    }

    @Test
    void testSortFromPaginateDTO() {
        BranchListRequestDTO dto = new BranchListRequestDTO();
        dto.setSort(Map.of("name", "asc"));

        assertNotNull(dto.getSort());
        assertEquals("asc", dto.getSort().get("name"));
    }

    @Test
    void testPhase3FilterFields() {
        BranchListRequestDTO dto = new BranchListRequestDTO();
        assertNull(dto.getCountryId());
        assertNull(dto.getDistrictIds());
        assertNull(dto.getChiefdomIds());

        dto.setCountryId(1L);
        dto.setDistrictIds(List.of(10L, 20L));
        dto.setChiefdomIds(List.of(100L));

        assertEquals(1L, dto.getCountryId());
        assertEquals(List.of(10L, 20L), dto.getDistrictIds());
        assertEquals(List.of(100L), dto.getChiefdomIds());
    }
}
