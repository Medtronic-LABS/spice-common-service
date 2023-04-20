package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.List;

@Data
public class FillPrescriptionRequestDTO extends CommonRequestDTO {

    private List<PrescriptionDTO> prescriptions;

}
