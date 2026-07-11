package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * This is a DTO class for sub village entity.
 * </p>
 * <p>
 * <b>SS Assignment Information:</b>
 * When a sub-village is assigned to a Shasthya Shebika (SS), the following fields
 * are automatically populated by the service layer:
 * <ul>
 *   <li>{@code assignedShasthyaShebikaId} - The internal ID of the assigned SS</li>
 *   <li>{@code assignedShasthyaShebikaName} - The name of the assigned SS (for display)</li>
 *   <li>{@code assignedShasthyaShebikaSsId} - The SS identifier (SS01, SS02, etc.)</li>
 *   <li>{@code assignedShasthyaShebikaIsActive} - Whether the sub-village has at least one active SS assignment</li>
 * </ul>
 * These fields are populated via batch queries for performance optimization.
 * If a sub-village is not assigned to any SS, these fields will be {@code null}.
 * </p>
 * 
 * @author Created for UHIS-41
 * @since Feb 05, 2026
 */
@Data
@NoArgsConstructor
public class SubVillageDTO {

    private Long id;

    private String name;

    private String code;

    private String type;

    private Long villageId;

    private Long chiefdomId;

    private Long countryId;

    private Long districtId;

    private String chiefdomCode;

    private String districtCode;

    private Boolean isDistrictSubVillage;

    /**
     * <p>
     * The internal ID of the Shasthya Shebika (SS) assigned to this sub-village.
     * </p>
     * <p>
     * This field is automatically populated when the sub-village has an SS assignment.
     * If the sub-village is not assigned to any SS, this field will be {@code null}.
     * </p>
     */
    private Long assignedShasthyaShebikaId;

    /**
     * <p>
     * The name of the Shasthya Shebika (SS) assigned to this sub-village.
     * </p>
     * <p>
     * This field is automatically populated for display purposes when the sub-village
     * has an SS assignment. If the sub-village is not assigned to any SS, this field will be {@code null}.
     * </p>
     */
    private String assignedShasthyaShebikaName;

    /**
     * <p>
     * The SS identifier (SS01, SS02, etc.) of the Shasthya Shebika assigned to this sub-village.
     * </p>
     * <p>
     * This field contains the formatted SS ID from metadata (SS01 to SS50).
     * If the sub-village is not assigned to any SS, this field will be {@code null}.
     * </p>
     */
    private String assignedShasthyaShebikaSsId;

    /**
     * <p>
     * Indicates whether this sub-village has at least one active SS user assignment.
     * </p>
     * <ul>
     *   <li>{@code true} - assigned to at least one active SS user (even if also assigned to inactive SS users)</li>
     *   <li>{@code false} - assigned to one or more SS users, but all assignments are inactive</li>
     *   <li>{@code null} - not assigned to any SS user</li>
     * </ul>
     */
    private Boolean assignedShasthyaShebikaIsActive;

    public SubVillageDTO(Long id, String name, Long villageId) {
        this.id = id;
        this.name = name;
        this.villageId = villageId;
    }
}

