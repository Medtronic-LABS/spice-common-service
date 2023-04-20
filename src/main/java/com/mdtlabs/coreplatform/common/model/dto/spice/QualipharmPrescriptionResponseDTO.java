package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

/**
 * <p>
 * This class is an DTO class for Program entity.
 * </p>
 */
@Data
public class QualipharmPrescriptionResponseDTO {

    private String medicationName;

    private int requestedDays;

    private int dispensedDays;

}
