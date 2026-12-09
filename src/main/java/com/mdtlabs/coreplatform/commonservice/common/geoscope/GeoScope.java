package com.mdtlabs.coreplatform.commonservice.common.geoscope;

import java.util.Collections;
import java.util.List;

import lombok.Getter;

/**
 * <p>
 * Resolved geographic scope for the current user, shared by every service that scopes
 * admin/report data by geography (UHIS-3593). Replaces the per-service duplicate of this class
 * that used role names (AREA_MANAGER/DIVISIONAL_MANAGER/HEAD_OFFICE) for {@link ScopeType}; this
 * one uses the same vocabulary as {@code role.geo_scope_level} so a role never needs a name this
 * class recognizes - only the right {@code geo_scope_level} value.
 * </p>
 */
@Getter
public class GeoScope {

    public enum ScopeType {
        NONE,
        DIVISION,
        DISTRICT,
        CHIEFDOM
    }

    private final ScopeType scopeType;
    private final List<Long> divisionIds;
    private final List<Long> districtIds;
    private final List<Long> chiefdomIds;

    private GeoScope(ScopeType scopeType, List<Long> divisionIds, List<Long> districtIds, List<Long> chiefdomIds) {
        this.scopeType = scopeType;
        this.divisionIds = divisionIds == null ? List.of() : List.copyOf(divisionIds);
        this.districtIds = districtIds == null ? List.of() : List.copyOf(districtIds);
        this.chiefdomIds = chiefdomIds == null ? List.of() : List.copyOf(chiefdomIds);
    }

    public static GeoScope unrestricted() {
        return new GeoScope(ScopeType.NONE, Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
    }

    public static GeoScope chiefdomScoped(List<Long> chiefdomIds, List<Long> districtIds) {
        return new GeoScope(ScopeType.CHIEFDOM, Collections.emptyList(), districtIds, chiefdomIds);
    }

    public static GeoScope districtScoped(List<Long> districtIds) {
        return new GeoScope(ScopeType.DISTRICT, Collections.emptyList(), districtIds, Collections.emptyList());
    }

    /**
     * Not wired up by UHIS-3593 (no role uses it yet) - exists so UHIS-3580/3581 (DSO) can use this
     * same class once they add their division+district filtering logic, without another resolver
     * rewrite.
     */
    public static GeoScope divisionScoped(List<Long> divisionIds, List<Long> districtIds) {
        return new GeoScope(ScopeType.DIVISION, divisionIds, districtIds, Collections.emptyList());
    }

    public boolean isGeoScoped() {
        return scopeType != ScopeType.NONE;
    }

    public boolean hasNoAccess() {
        if (!isGeoScoped()) {
            return false;
        }
        return switch (scopeType) {
            case CHIEFDOM -> chiefdomIds.isEmpty();
            case DISTRICT -> districtIds.isEmpty();
            case DIVISION -> divisionIds.isEmpty();
            default -> false;
        };
    }

    public boolean isDistrictScoped() {
        return scopeType == ScopeType.DISTRICT;
    }
}
