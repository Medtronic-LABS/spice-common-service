package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

/**
 * Unit tests for BranchListRequestDTO (Phase 1: Branch/AM/DM implementation).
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
}
