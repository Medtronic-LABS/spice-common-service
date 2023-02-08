package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import lombok.Data;

/**
 * <p>
 * Patient lab test response DTO is used to store response of patient
 * lab test.
 * </p>
 * 
 * @author VigneshKumar created on Jun 30, 2022
 */
@Data
public class PatientLabTestResponseDTO implements Serializable {

	private static final long serialVersionUID = 4342728027730218148L;

	private List<PatientLabTestDTO> patientLabTest;

	private List<Map> patientLabtestDates;
}
