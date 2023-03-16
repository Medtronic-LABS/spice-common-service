package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * <p>
 * Data Transfer Object for the PrescriptionMedication details.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
@AllArgsConstructor
public class PrescriptionMedicationDTO {
    private String siteName;
    private Long sequenceId;
    private String medicationName;
    private String brandName;
    private String classificationName;
    private String dosageFormName;
    private String dosageUnit;
    private String dosageStrength;
    private String dosageFrequencyName;
    private Integer prescDuration;
    private Date createdAt;
    private Date updatedAt;
    private Date prescriptionFillDate;
}
