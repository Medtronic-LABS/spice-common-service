package com.mdtlabs.coreplatform.common.model.entity.spice;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import lombok.Data;

@Data
@Entity
@Table(name = TableConstants.TABLE_INVENTORY)
public class Inventory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = ErrorConstants.MEDICATION_NAME_NOT_NULL)
    @Column(name = FieldConstants.MEDICATION_NAME)
    private String medicationName;

    @NotNull(message = ErrorConstants.DISPENSED_QUANTITY_NOT_NULL)
    @Column(name = FieldConstants.DISPENSED_QUANTITY)
    private long dispensedQuantity;

    @NotNull(message = ErrorConstants.DISPENSED_DATE_NOT_NULL)
    @Column(name = FieldConstants.DISPENSED_DATE)
    private Date dispensedDate;

    @NotNull(message = ErrorConstants.INVENTORY_ID_NOT_NULL)
    @Column(name = FieldConstants.INVENTORY_ID)
    private String inventoryId;

    @NotNull(message = ErrorConstants.PRODUCT_NUMBER_NOT_NULL)
    @Column(name = FieldConstants.PRODUCT_NUMBER)
    private String productNumber;

    @NotNull(message = ErrorConstants.FILL_PRESCRIPTION_NOT_NULL)
    @Column(name = FieldConstants.FILL_PRESCRIPTION)
    private String fillPrescription;

    @Column(name = FieldConstants.NOTES)
    private String notes;
}
