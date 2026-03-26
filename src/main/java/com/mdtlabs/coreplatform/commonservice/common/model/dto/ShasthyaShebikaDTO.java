package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import com.mdtlabs.coreplatform.commonservice.common.ErrorConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * <p>
 * DTO for Shasthya Shebika entity with sub-village assignments.
 * </p>
 *
 * @author UHIS Team
 */
@Data
@NoArgsConstructor
public class ShasthyaShebikaDTO {

    private Long id;

    @NotBlank(message = ErrorConstants.SS_NAME_NOT_BLANK)
    private String name;

    private String phoneNumber;

    @NotBlank(message = ErrorConstants.SS_ID_NOT_BLANK)
    private String ssId;  // SS01, SS02, etc.

    private Long shasthyaKormiId;

    /** true = active assignment, false = deactivated assignment */

    private Boolean isActive;

    private String shasthyaKormiName;  // For display purposes

    private List<SubVillageDTO> subVillages;  // Assigned sub-villages
}

