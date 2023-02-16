package com.mdtlabs.coreplatform.common.model.entity.spice;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * This class represents the CountryClassification entity. 
 * 
 * @author Niraimathi S
 *
 */
@Entity
@Table(name = TableConstants.TABLE_COUNTRY_CLASSIFICATION)
@Data
public class CountryClassification extends TenantBaseEntity {
	private static final long serialVersionUID = 1L;

	@JoinColumn(name = FieldConstants.CLASSIFICATION_ID)
	@ManyToOne
	private transient Classification classification;
	
	@Column(name = FieldConstants.COUNTRY_ID)
	private Long countryId;
}
