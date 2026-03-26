package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import com.mdtlabs.coreplatform.commonservice.common.ErrorConstants;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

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
}

