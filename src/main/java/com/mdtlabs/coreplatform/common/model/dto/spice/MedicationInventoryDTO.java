package com.mdtlabs.coreplatform.common.model.dto.spice;

import javax.validation.constraints.NotBlank;

import com.mdtlabs.coreplatform.common.ErrorConstants;

import lombok.Data;

@Data
public class MedicationInventoryDTO {

    @NotBlank(message = ErrorConstants.MEDICATION_NAME_NOT_NULL)
    private String name;

    @NotBlank(message = ErrorConstants.COUNTRY_NAME_NOT_NULL)
    private String country;

    @NotBlank(message = ErrorConstants.BRAND_NAME_NOT_NULL)
    private String brand;

    @NotBlank(message = ErrorConstants.CLASSIFICATION_NAME_NOT_NULL)
    private String classification_name;

    @NotBlank(message = ErrorConstants.DOSAGE_FORM_NAME_NOT_NULL)
    private String dosage_form;

    @NotBlank(message = ErrorConstants.PRODUCT_NUMBER_NOT_NULL)
    private String product_number;
}
