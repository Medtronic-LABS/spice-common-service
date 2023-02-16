package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.mdtlabs.coreplatform.common.model.entity.spice.PatientLabTestResult;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class PatientLabTestResultResponseDTO {
    private String comment;
    private Date resultDate;
    private List<PatientLabTestResult> patientLabTestResults;
}
