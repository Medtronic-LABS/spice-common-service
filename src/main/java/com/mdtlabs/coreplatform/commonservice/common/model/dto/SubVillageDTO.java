package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.Date;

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

    /** Whether the assigned SS record is active; {@code null} when unassigned. */
    private Boolean assignedShasthyaShebikaIsActive;

    /** Whether the assigned SS record is soft-deleted; {@code null} when unassigned. */
    private Boolean assignedShasthyaShebikaIsDeleted;

    /** The user id of the SK (Shasthya Kormi) the assigned SS belongs to; {@code null} when unassigned. */
    private Long assignedShasthyaKormiId;

    /** Display name of the SK the assigned SS belongs to; {@code null} when unassigned. */
    private String assignedShasthyaKormiName;

    /** Whether the SK user of the assigned SS is active; {@code null} when unassigned. */
    private Boolean assignedShasthyaKormiIsActive;

    /** Whether the SK user of the assigned SS is soft-deleted; {@code null} when unassigned. */
    private Boolean assignedShasthyaKormiIsDeleted;

    /**
     * <p>
     * Previous-assignment history for a sub-village that currently has no active SS assignment.
     * Populated only when the sub-village is unassigned but was previously assigned to an SS
     * (e.g. the SS was deactivated/deleted or the assignment was removed). Reflects the most
     * recent historical {@code ss_sub_village} row.
     * </p>
     * {@code null} when the sub-village is currently assigned or was never assigned.
     */
    private Long previousShasthyaShebikaId;

    /** SS identifier (SS01, SS02, …) of the most recent previous assignment; {@code null} when none. */
    private String previousShasthyaShebikaSsId;

    /** Name of the SS from the most recent previous assignment; {@code null} when none. */
    private String previousShasthyaShebikaName;

    /** Whether the previously-assigned SS is currently active; {@code null} when none. */
    private Boolean previousShasthyaShebikaIsActive;

    /** Whether the previously-assigned SS is currently soft-deleted; {@code null} when none. */
    private Boolean previousShasthyaShebikaIsDeleted;

    /** The user id of the SK the previously-assigned SS belongs to; {@code null} when none. */
    private Long previousShasthyaKormiId;

    /** Display name of the SK the previously-assigned SS belongs to; {@code null} when none. */
    private String previousShasthyaKormiName;

    /** Whether the SK of the previously-assigned SS is currently active; {@code null} when none. */
    private Boolean previousShasthyaKormiIsActive;

    /** Whether the SK of the previously-assigned SS is currently soft-deleted; {@code null} when none. */
    private Boolean previousShasthyaKormiIsDeleted;

    /** When the sub-village became unassigned (the historical row's {@code updated_at}); {@code null} when none. */
    private Date previousAssignmentUnassignedAt;

    /**
     * <p>
     * When this sub-village was assigned to the SS in whose context this DTO is returned
     * (i.e. {@code ss_sub_village.created_at} of the assignment row).
     * </p>
     * <p>
     * Only populated in SS-scoped responses (e.g. shasthya-shebika by-shasthya-kormi-id);
     * {@code null} elsewhere. Note that for migrated districts this reflects the data
     * migration timestamp rather than the historical assignment date.
     * </p>
     */
    private Date assignedAt;

    public SubVillageDTO(Long id, String name, Long villageId) {
        this.id = id;
        this.name = name;
        this.villageId = villageId;
    }
}

