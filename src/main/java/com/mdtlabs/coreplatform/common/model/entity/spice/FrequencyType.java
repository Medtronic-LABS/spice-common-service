package com.mdtlabs.coreplatform.common.model.entity.spice;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;

import lombok.Data;

@Entity
@Data
@Table(name = TableConstants.TABLE_FREQUENCY_TYPE)
public class FrequencyType  extends BaseEntity{
	
	@Column(name = FieldConstants.TYPE)
	private String type;
	
    @Column(name = FieldConstants.CULTURE_ID)
    private long cultureId;
    
	@Column(name = FieldConstants.CULTURE_VALUE)
	private String cultureValue;

	@Column(name = FieldConstants.DISPLAY_ORDER)
	private Integer displayOrder;

}
