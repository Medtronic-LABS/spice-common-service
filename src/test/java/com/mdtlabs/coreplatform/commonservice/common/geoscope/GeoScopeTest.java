package com.mdtlabs.coreplatform.commonservice.common.geoscope;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * UHIS-3593: direct unit tests for {@link GeoScope}, previously only exercised indirectly through
 * consumer-service mocks (user-service/admin-service GeoScopeServiceTest).
 */
class GeoScopeTest {

    @Test
    void unrestricted_isNotGeoScopedAndHasAccess() {
        GeoScope scope = GeoScope.unrestricted();

        assertFalse(scope.isGeoScoped());
        assertFalse(scope.hasNoAccess());
        assertEquals(GeoScope.ScopeType.NONE, scope.getScopeType());
        assertEquals(List.of(), scope.getChiefdomIds());
        assertEquals(List.of(), scope.getDistrictIds());
        assertEquals(List.of(), scope.getDivisionIds());
    }

    @Test
    void chiefdomScoped_isGeoScopedWithGivenIds() {
        GeoScope scope = GeoScope.chiefdomScoped(List.of(1L, 2L), List.of(10L));

        assertTrue(scope.isGeoScoped());
        assertFalse(scope.hasNoAccess());
        assertEquals(GeoScope.ScopeType.CHIEFDOM, scope.getScopeType());
        assertEquals(List.of(1L, 2L), scope.getChiefdomIds());
        assertEquals(List.of(10L), scope.getDistrictIds());
        assertEquals(List.of(), scope.getDivisionIds());
    }

    @Test
    void chiefdomScoped_emptyChiefdomIds_hasNoAccess() {
        GeoScope scope = GeoScope.chiefdomScoped(List.of(), List.of());

        assertTrue(scope.isGeoScoped());
        assertTrue(scope.hasNoAccess());
    }

    @Test
    void districtScoped_isGeoScopedAndDistrictScoped() {
        GeoScope scope = GeoScope.districtScoped(List.of(5L, 6L));

        assertTrue(scope.isGeoScoped());
        assertTrue(scope.isDistrictScoped());
        assertFalse(scope.hasNoAccess());
        assertEquals(GeoScope.ScopeType.DISTRICT, scope.getScopeType());
        assertEquals(List.of(5L, 6L), scope.getDistrictIds());
    }

    @Test
    void districtScoped_emptyDistrictIds_hasNoAccess() {
        GeoScope scope = GeoScope.districtScoped(List.of());

        assertTrue(scope.hasNoAccess());
    }

    @Test
    void divisionScoped_isGeoScopedWithDivisionAndDerivedDistricts() {
        GeoScope scope = GeoScope.divisionScoped(List.of(7L), List.of(70L, 71L));

        assertTrue(scope.isGeoScoped());
        assertFalse(scope.isDistrictScoped());
        assertFalse(scope.hasNoAccess());
        assertEquals(GeoScope.ScopeType.DIVISION, scope.getScopeType());
        assertEquals(List.of(7L), scope.getDivisionIds());
        assertEquals(List.of(70L, 71L), scope.getDistrictIds());
    }

    @Test
    void divisionScoped_emptyDivisionIds_hasNoAccess() {
        GeoScope scope = GeoScope.divisionScoped(List.of(), List.of());

        assertTrue(scope.hasNoAccess());
    }

    @Test
    void factoryMethods_nullLists_resolveToEmptyNotNull() {
        GeoScope chiefdom = GeoScope.chiefdomScoped(null, null);
        GeoScope district = GeoScope.districtScoped(null);
        GeoScope division = GeoScope.divisionScoped(null, null);

        assertEquals(List.of(), chiefdom.getChiefdomIds());
        assertEquals(List.of(), chiefdom.getDistrictIds());
        assertEquals(List.of(), district.getDistrictIds());
        assertEquals(List.of(), division.getDivisionIds());
        assertEquals(List.of(), division.getDistrictIds());
    }

    @Test
    void idLists_areImmutableCopiesNotLiveViewsOfTheInput() {
        List<Long> mutableChiefdomIds = new ArrayList<>(List.of(1L, 2L));

        GeoScope scope = GeoScope.chiefdomScoped(mutableChiefdomIds, List.of());
        mutableChiefdomIds.add(99L);

        assertEquals(List.of(1L, 2L), scope.getChiefdomIds());
        assertThrowsUnsupported(() -> scope.getChiefdomIds().add(3L));
    }

    private void assertThrowsUnsupported(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected: the returned list must not be modifiable
        }
    }
}
