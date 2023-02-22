package com.mdtlabs.coreplatform.common.model.dto.cfr;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * <p>
 * Data Transfer Object for the Prescription List details.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
@AllArgsConstructor
public class PrescriptionDTO {

    private String month;
    private String year;
}
