package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.Date;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.mdtlabs.coreplatform.commonservice.common.ErrorConstants;

/**
 * <p>
 * DTO for creating/updating SS with sub-village assignments.
 * </p>
 *
 * @author UHIS Team
 */
@Data
@NoArgsConstructor
public class ShasthyaShebikaAssignmentDTO {

    @NotBlank(message = ErrorConstants.SS_NAME_NOT_BLANK)
    private String name;

    private String phoneNumber;

    @NotBlank(message = ErrorConstants.SS_ID_NOT_BLANK)
    private String ssId;  // SS01-SS50 from metadata

    @NotNull(message = ErrorConstants.SHASTIYA_KORMI_ID_NOT_NULL)
    private Long shasthyaKormiId;

    private List<Long> subVillageIds;  // List of sub-village IDs to assign

    /** When non-null, sets SS active flag (used on update). */
    private Boolean isActive;

    /**
     * Expected as ISO-8601 with an explicit offset (or epoch millis) - a date-only value like
     * {@code "2026-01-01"} is parsed as UTC midnight by Jackson, which is 06:00 in Bangladesh.
     */
    @JsonAlias("effective_from")
    private Date effectiveFrom;

    @JsonAlias("effective_to")
    private Date effectiveTo;
}
