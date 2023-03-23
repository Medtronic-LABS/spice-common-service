package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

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
public class PatientLabTestResponseDTO {

	private List<PatientLabTestDTO> patientLabTest;

	private List patientLabtestDates;
}
