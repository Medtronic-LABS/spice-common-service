package com.mdtlabs.coreplatform.common.model.entity.spice;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 
 * This Medication Class is used to get Medication Entity.
 * 
 * @author Niraimathi
 *
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_MEDICATION_COUNTRY_DETAIL, uniqueConstraints = {
        @UniqueConstraint(name = Constants.MEDICATION_UNIQUE_KEY, columnNames = { FieldConstants.MEDICATION_NAME,
                FieldConstants.COUNTRY_ID, FieldConstants.CLASSIFICATION_ID, FieldConstants.BRAND_ID, FieldConstants.DOSAGE_FORM_ID }) })
public class Medication extends TenantBaseEntity {

	private static final long serialVersionUID = 1L;

	@NotBlank(message = ErrorConstants.MEDICATION_NAME_NOT_NULL)
	@Column(name = FieldConstants.MEDICATION_NAME)
	private String medicationName;

	@NotBlank(message = ErrorConstants.CLASSIFICATION_NAME_NOT_NULL)
	@Column(name = FieldConstants.CLASSIFICATION_NAME)
	private String classificationName;

	@NotBlank(message = ErrorConstants.BRAND_NAME_NOT_NULL)
	@Column(name = FieldConstants.BRAND_NAME)
	private String brandName;

	@NotBlank(message = ErrorConstants.DOSAGE_FORM_NAME_NOT_NULL)
	@Column(name = FieldConstants.DOSAGE_FORM_NAME)
	private String dosageFormName;

	@Column(name = FieldConstants.DOSAGE_UNIT_NAME)
	private String dosageUnitName;

	@NotNull(message = ErrorConstants.COUNTRY_ID_NOT_NULL)
	@Column(name = FieldConstants.COUNTRY_ID)
	private Long countryId;

	@NotNull(message = ErrorConstants.CLASSIFICATION_ID_NOT_NULL)
	@Column(name = FieldConstants.CLASSIFICATION_ID)
	private Long classificationId;

	@NotNull(message = ErrorConstants.DOSAGE_FORM_ID_NOT_NULL)
	@Column(name = FieldConstants.DOSAGE_FORM_ID)
	private Long dosageFormId;

	@NotNull(message = ErrorConstants.BRAND_ID_NOT_NULL)
	@Column(name = FieldConstants.BRAND_ID)
	private Long brandId;

	@Column(name = FieldConstants.DISPLAY_ORDER)
	private int displayOrder;

	@Column(name = FieldConstants.PRODUCT_NUMBER)
	private String productNumber;

	@Column(name = FieldConstants.TYPE)
	private String type;
	
	@NotNull
	@JoinColumn(name = FieldConstants.CATEGORY)
	@ManyToOne(fetch = FetchType.LAZY)
	private Category category;

	@Transient
	private Boolean isQualipharmEnabled;

	public Medication() {
	}

	public Medication(Long id) {
		super(id);
	}
}
