package com.mdtlabs.coreplatform.common.model.entity;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * This class is an entity class for sub county table.
 * </p>
 * 
 * @author VigneshKumar created on Jun 2022
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_SUB_COUNTY)
public class Subcounty extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@NotEmpty(message = ErrorConstants.SUB_COUNTY_NAME_NOT_NULL)
	@Column(name = FieldConstants.NAME)
	private String name;
	
	@Column(name = FieldConstants.DISPLAY_ORDER)
	private int displayOrder;

	@NotNull(message = ErrorConstants.COUNTRY_NOT_NULL)
	@Column(name = FieldConstants.COUNTRY_ID)
	private Long countryId;

	@NotNull(message = ErrorConstants.COUNTY_NOT_NULL)
	@Column(name = FieldConstants.COUNTY_ID)
	private Long countyId;

}
