package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.mdtlabs.coreplatform.common.ErrorConstants;

import lombok.Data;

@Data
public class InventoryDTO extends CommonRequestDTO {

    @NotBlank(message = ErrorConstants.MEDICATION_NAME_NOT_NULL)
    private String medication_name;

    @NotNull(message = ErrorConstants.DISPENSED_QUANTITY_NOT_NULL)
    private long dispensed_quantity;

    @NotNull(message = ErrorConstants.DISPENSED_DATE_NOT_NULL)
    private Date dispensed_date;

    @NotNull(message = ErrorConstants.INVENTORY_ID_NOT_NULL)
    private String inventory_id;

    @NotNull(message = ErrorConstants.PRODUCT_NUMBER_NOT_NULL)
    private String product_number;

    @NotNull(message = ErrorConstants.FILL_PRESCRIPTION_NOT_NULL)
    private String fill_prescription;

    private String notes;
}
