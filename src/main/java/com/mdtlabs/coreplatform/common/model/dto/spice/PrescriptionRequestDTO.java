package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.springframework.web.multipart.MultipartFile;

import com.mdtlabs.coreplatform.common.ErrorConstants;

import lombok.Data;

@Data
public class PrescriptionRequestDTO {
    
    @NotNull(message = ErrorConstants.PATIENT_TRACK_ID_NOT_NULL)
	private Long patientTrackId;
	
    @NotNull(message = ErrorConstants.PATIENT_VISIT_ID_NOT_NULL)
	private Long patientVisitId;
	
	private Long tenantId;
		
	private String signature;
	
	@NotNull(message = ErrorConstants.SIGNATURE_REQUIRED)
	private MultipartFile signatureFile;
	
	@Valid
	private List<PrescriptionDTO> prescriptionList;

}
