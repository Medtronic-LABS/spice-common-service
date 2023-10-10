package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.mdtlabs.coreplatform.common.ErrorConstants;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * DTO class for prescription
 * 
 * @author Jeyaharini T A
 *
 */
@Data
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class PrescriptionDTO {
	private Long id;
	
	@NotNull(message = ErrorConstants.MEDICATION_ID_NOT_NULL)
	private Long medicationId;
	
	@NotNull(message = ErrorConstants.DOSAGE_FREQUENCY_NOT_NULL)
	private Long dosageFrequencyId;
	
	@NotNull(message = ErrorConstants.DOSAGE_UNIT_NOT_NULL)	
	private Long dosageUnitId;
	
	private Date endDate;
	
	private Integer prescribedDays;
	
	private String classificationName;
	
	private String brandName;
	
	@NotEmpty(message = ErrorConstants.MEDICATION_NAME_NOT_NULL)
	private String medicationName;
	
	@NotEmpty(message = ErrorConstants.DOSAGE_UNIT_VALUE_NOT_NULL)
	private String dosageUnitValue;
	
	@NotEmpty(message = ErrorConstants.DOSAGE_UNIT_NAME_NOT_NULL)
	private String dosageUnitName;
	
	@NotEmpty(message = ErrorConstants.DOSAGE_FREQUENCY_NAME_NOT_NULL)
	private String dosageFrequencyName;
	
	private String instructionNote;
	
	@NotEmpty(message = ErrorConstants.DOSAGE_FORM_NAME_NOT_NULL)
	private String dosageFormName;
	
	private Boolean isActive;
	
	private Boolean isDeleted;
	
	private Date prescribedSince;
	
	private Integer prescriptionRemainingDays;
	
	private Date discontinuedOn;

	private Long patientVisitId;

	private Long patientTrackId;

	private String signature;

	private String discontinuedReason;

	private Integer remainingPrescriptionDays;

	private Integer prescriptionFilledDays;

	private String reason;

	private String productNumber;

	private boolean isPartialDispense;

	public PrescriptionDTO() {
	}

	public PrescriptionDTO(String medicationName, String dosageUnitValue, String dosageUnitName,
			String dosageFrequencyName,
			String dosageFormName) {
		this.medicationName = medicationName;
		this.dosageUnitValue = dosageUnitValue;
		this.dosageUnitName = dosageUnitName;
		this.dosageFrequencyName = dosageFrequencyName;
		this.dosageFormName = dosageFormName;
	}

	
}
