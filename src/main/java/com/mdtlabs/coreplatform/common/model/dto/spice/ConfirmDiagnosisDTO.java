package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConfirmDiagnosisDTO extends CommonRequestDTO {

	private Boolean isConfirmDiagnosis;

	private List<String> confirmDiagnosis;

	private String diagnosisComments;

}
