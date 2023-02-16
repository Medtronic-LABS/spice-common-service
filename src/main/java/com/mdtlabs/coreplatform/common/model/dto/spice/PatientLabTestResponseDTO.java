package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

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

	private transient List<PatientLabTestDTO> patientLabTest;

	private transient List patientLabtestDates;
}
