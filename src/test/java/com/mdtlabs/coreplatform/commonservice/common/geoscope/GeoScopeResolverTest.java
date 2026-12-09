package com.mdtlabs.coreplatform.commonservice.common.geoscope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;

/**
 * UHIS-3593: direct unit tests for {@link GeoScopeResolver}, previously only exercised indirectly
 * through consumer-service mocks (user-service/admin-service GeoScopeServiceTest). Each supplier
 * argument asserts it is never called when the resolved level doesn't need it, matching the
 * resolver's own documented lazy-supplier contract.
 */
class GeoScopeResolverTest {

    private static final Supplier<List<Long>> UNUSED_SUPPLIER = () -> fail("supplier should not be called");
    private static final UnaryOperator<List<Long>> UNUSED_OPERATOR = ids -> fail("operator should not be called");

    @Test
    void resolve_nullRoles_returnsUnrestricted() {
        GeoScope scope = GeoScopeResolver.resolve(null,
                UNUSED_SUPPLIER, UNUSED_OPERATOR, UNUSED_SUPPLIER, UNUSED_SUPPLIER, UNUSED_OPERATOR);

        assertFalse(scope.isGeoScoped());
    }

    @Test
    void resolve_emptyRoles_returnsUnrestricted() {
        GeoScope scope = GeoScopeResolver.resolve(List.of(),
                UNUSED_SUPPLIER, UNUSED_OPERATOR, UNUSED_SUPPLIER, UNUSED_SUPPLIER, UNUSED_OPERATOR);

        assertFalse(scope.isGeoScoped());
    }

    @Test
    void resolve_roleWithNullLevel_returnsUnrestricted() {
        GeoScope scope = GeoScopeResolver.resolve(List.of(roleWithLevel(null)),
                UNUSED_SUPPLIER, UNUSED_OPERATOR, UNUSED_SUPPLIER, UNUSED_SUPPLIER, UNUSED_OPERATOR);

        assertFalse(scope.isGeoScoped());
    }

    /**
     * UHIS-3593 P2: an unrecognized, non-null level (a typo, or bad data) is currently treated
     * exactly like "no level" - fail-open to unrestricted - because {@code highestGeoScopeLevel}
     * only matches the three known constants and falls through otherwise. A CHECK constraint on
     * the DB column (V2026_12_08_001) is the actual mitigation; this test documents the resolver's
     * own behavior for this case so a future change here is a deliberate decision, not a surprise.
     */
    @Test
    void resolve_unrecognizedLevel_fallsOpenToUnrestricted() {
        GeoScope scope = GeoScopeResolver.resolve(List.of(roleWithLevel("BOGUS")),
                UNUSED_SUPPLIER, UNUSED_OPERATOR, UNUSED_SUPPLIER, UNUSED_SUPPLIER, UNUSED_OPERATOR);

        assertFalse(scope.isGeoScoped());
    }

    @Test
    void resolve_chiefdomLevel_callsOnlyChiefdomSuppliers() {
        GeoScope scope = GeoScopeResolver.resolve(List.of(roleWithLevel(GeoScopeResolver.LEVEL_CHIEFDOM)),
                () -> List.of(4L),
                ids -> List.of(40L),
                UNUSED_SUPPLIER,
                UNUSED_SUPPLIER,
                UNUSED_OPERATOR);

        assertEquals(GeoScope.ScopeType.CHIEFDOM, scope.getScopeType());
        assertEquals(List.of(4L), scope.getChiefdomIds());
        assertEquals(List.of(40L), scope.getDistrictIds());
    }

    @Test
    void resolve_districtLevel_callsOnlyDistrictSupplier() {
        GeoScope scope = GeoScopeResolver.resolve(List.of(roleWithLevel(GeoScopeResolver.LEVEL_DISTRICT)),
                UNUSED_SUPPLIER,
                UNUSED_OPERATOR,
                () -> List.of(5L, 6L),
                UNUSED_SUPPLIER,
                UNUSED_OPERATOR);

        assertEquals(GeoScope.ScopeType.DISTRICT, scope.getScopeType());
        assertEquals(List.of(5L, 6L), scope.getDistrictIds());
    }

    @Test
    void resolve_divisionLevel_callsOnlyDivisionSuppliers() {
        GeoScope scope = GeoScopeResolver.resolve(List.of(roleWithLevel(GeoScopeResolver.LEVEL_DIVISION)),
                UNUSED_SUPPLIER,
                UNUSED_OPERATOR,
                UNUSED_SUPPLIER,
                () -> List.of(7L),
                ids -> List.of(70L, 71L));

        assertEquals(GeoScope.ScopeType.DIVISION, scope.getScopeType());
        assertEquals(List.of(7L), scope.getDivisionIds());
        assertEquals(List.of(70L, 71L), scope.getDistrictIds());
    }

    /**
     * CHIEFDOM is the most specific level and takes priority over the others if a user somehow
     * holds roles at more than one level - matching the old code's AM-checked-before-DM/HO order.
     */
    @Test
    void resolve_multipleRoles_chiefdomTakesPriorityOverDistrict() {
        GeoScope scope = GeoScopeResolver.resolve(
                List.of(roleWithLevel(GeoScopeResolver.LEVEL_DISTRICT), roleWithLevel(GeoScopeResolver.LEVEL_CHIEFDOM)),
                () -> List.of(4L),
                ids -> List.of(40L),
                UNUSED_SUPPLIER,
                UNUSED_SUPPLIER,
                UNUSED_OPERATOR);

        assertEquals(GeoScope.ScopeType.CHIEFDOM, scope.getScopeType());
    }

    @Test
    void resolve_multipleRoles_districtTakesPriorityOverDivision() {
        GeoScope scope = GeoScopeResolver.resolve(
                List.of(roleWithLevel(GeoScopeResolver.LEVEL_DIVISION), roleWithLevel(GeoScopeResolver.LEVEL_DISTRICT)),
                UNUSED_SUPPLIER,
                UNUSED_OPERATOR,
                () -> List.of(5L),
                UNUSED_SUPPLIER,
                UNUSED_OPERATOR);

        assertEquals(GeoScope.ScopeType.DISTRICT, scope.getScopeType());
    }

    @Test
    void resolve_chiefdomSupplierReturnsNullsAndDuplicates_distinctFiltered() {
        GeoScope scope = GeoScopeResolver.resolve(List.of(roleWithLevel(GeoScopeResolver.LEVEL_CHIEFDOM)),
                () -> java.util.Arrays.asList(4L, null, 4L, 5L),
                ids -> List.of(),
                UNUSED_SUPPLIER,
                UNUSED_SUPPLIER,
                UNUSED_OPERATOR);

        assertEquals(List.of(4L, 5L), scope.getChiefdomIds());
    }

    private RoleDTO roleWithLevel(String geoScopeLevel) {
        RoleDTO role = new RoleDTO();
        role.setGeoScopeLevel(geoScopeLevel);
        return role;
    }
}
