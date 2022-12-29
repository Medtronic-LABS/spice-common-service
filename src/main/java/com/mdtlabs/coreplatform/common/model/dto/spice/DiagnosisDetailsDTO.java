package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import lombok.Data;

@Data
public class DiagnosisDetailsDTO {

    private Boolean isConfirmDiagnosis;

    private List<String> provisionalDiagnosis;

    private List<String> confirmDiagnosis;

    public DiagnosisDetailsDTO(Boolean isConfirmDiagnosis, List<String> provisionalDiagnosis,
    List<String> confirmDiagnosis) {
        this.isConfirmDiagnosis = isConfirmDiagnosis;
        this.provisionalDiagnosis = provisionalDiagnosis;
        this.confirmDiagnosis = confirmDiagnosis;
    }

    public DiagnosisDetailsDTO() {
    }

    

    

}
