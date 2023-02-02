package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class PatientLabTestResponseDTO implements Serializable {

	private static final long serialVersionUID = 4342728027730218148L;

	private List<PatientLabTestDTO> patientLabTest;

	private List<Map> patientLabtestDates;
}
