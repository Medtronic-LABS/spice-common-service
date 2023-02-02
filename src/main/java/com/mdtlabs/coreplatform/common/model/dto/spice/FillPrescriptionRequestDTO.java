package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.mdtlabs.coreplatform.common.model.entity.spice.Prescription;
import lombok.Data;

import java.util.List;

@Data
public class FillPrescriptionRequestDTO extends CommonRequestDTO {

    private List<Prescription> prescriptions;

}
