package com.mdtlabs.coreplatform.commonservice.common.geoscope;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;

/**
 * <p>
 * UHIS-3593: the one place that turns a user's roles into a {@link GeoScope}, replacing the
 * duplicated {@code resolveForCurrentUser()} role-name branching in admin-service and
 * user-service. Reads each role's {@code geoScopeLevel} (already present on {@link RoleDTO} -
 * populated the same way {@code level}/{@code suiteAccessName} are, from the {@code role} table's
 * {@code geo_scope_level} column) instead of comparing role names, so a brand-new role gets
 * filtered correctly purely from seed data, with no code change here.
 * </p>
 * <p>
 * Deliberately has no repository/DB dependency of its own: callers keep their own existing
 * repositories and inject the actual lookups as suppliers, so this stays a plain, stateless
 * utility (doesn't change any consumer's constructor) and each service's user-to-area mapping
 * repository stays exactly where it already is.
 * </p>
 */
public final class GeoScopeResolver {

    public static final String LEVEL_CHIEFDOM = "CHIEFDOM";
    public static final String LEVEL_DISTRICT = "DISTRICT";
    public static final String LEVEL_DIVISION = "DIVISION";

    private GeoScopeResolver() {
    }

    /**
     * @param roles                      the current user's roles (geoScopeLevel read from each)
     * @param chiefdomIdsSupplier        fetches this user's {@code user_chiefdom} chiefdom ids - only
     *                                   called if a CHIEFDOM-level role is found
     * @param districtIdsFromChiefdomIds derives district ids from a set of chiefdom ids - only
     *                                   called alongside the chiefdom supplier above
     * @param districtIdsSupplier        fetches this user's {@code user_district} district ids - only
     *                                   called if a DISTRICT-level role is found
     * @param divisionIdsSupplier        fetches this user's {@code user_division} division ids - only
     *                                   called if a DIVISION-level role is found
     * @param districtIdsFromDivisionIds derives district ids from a set of division ids - only
     *                                   called alongside the division supplier above
     * @return the resolved scope; {@link GeoScope#unrestricted()} if no role carries a recognized
     *         {@code geoScopeLevel}
     */
    public static GeoScope resolve(List<RoleDTO> roles,
            Supplier<List<Long>> chiefdomIdsSupplier,
            UnaryOperator<List<Long>> districtIdsFromChiefdomIds,
            Supplier<List<Long>> districtIdsSupplier,
            Supplier<List<Long>> divisionIdsSupplier,
            UnaryOperator<List<Long>> districtIdsFromDivisionIds) {
        String highestLevel = highestGeoScopeLevel(roles);
        if (LEVEL_CHIEFDOM.equals(highestLevel)) {
            List<Long> chiefdomIds = distinctIds(chiefdomIdsSupplier.get());
            List<Long> districtIds = districtIdsFromChiefdomIds.apply(chiefdomIds);
            return GeoScope.chiefdomScoped(chiefdomIds, districtIds);
        }
        if (LEVEL_DISTRICT.equals(highestLevel)) {
            return GeoScope.districtScoped(distinctIds(districtIdsSupplier.get()));
        }
        if (LEVEL_DIVISION.equals(highestLevel)) {
            List<Long> divisionIds = distinctIds(divisionIdsSupplier.get());
            List<Long> districtIds = districtIdsFromDivisionIds.apply(divisionIds);
            return GeoScope.divisionScoped(divisionIds, districtIds);
        }
        return GeoScope.unrestricted();
    }

    /**
     * CHIEFDOM is the most specific level and takes priority if a user somehow holds roles at more
     * than one level, matching the old code's AM-checked-before-DM/HO ordering.
     */
    private static String highestGeoScopeLevel(List<RoleDTO> roles) {
        if (roles == null || roles.isEmpty()) {
            return null;
        }
        List<String> levels = roles.stream()
                .map(RoleDTO::getGeoScopeLevel)
                .filter(Objects::nonNull)
                .toList();
        if (levels.contains(LEVEL_CHIEFDOM)) {
            return LEVEL_CHIEFDOM;
        }
        if (levels.contains(LEVEL_DISTRICT)) {
            return LEVEL_DISTRICT;
        }
        if (levels.contains(LEVEL_DIVISION)) {
            return LEVEL_DIVISION;
        }
        return null;
    }

    private static List<Long> distinctIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream().filter(Objects::nonNull).distinct().toList();
    }
}
