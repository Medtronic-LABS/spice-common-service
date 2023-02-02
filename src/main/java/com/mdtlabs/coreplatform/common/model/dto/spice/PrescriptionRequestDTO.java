package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

@Data
public class PrescriptionRequestDTO {

	private Long patientTrackId;
	private Long patientVisitId;
	private Long tenantId;
	private String signature;
	private MultipartFile signatureFile;
	@Valid
	private List<PrescriptionDTO> prescriptionList;

}
