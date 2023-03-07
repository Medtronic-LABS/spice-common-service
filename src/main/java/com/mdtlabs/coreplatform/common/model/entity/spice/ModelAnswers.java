package com.mdtlabs.coreplatform.common.model.entity.spice;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;

import lombok.Data;

/**
 * <p>
 * This class is an entity used to represent answers for questions form the application.
 * </p>
 *
 * @author Niraimathi S created on Jun 30, 2022
 *
 */
@Data
@Entity
@Table(name = TableConstants.MODEL_ANSWERS)
public class ModelAnswers extends BaseEntity {

    private static final long serialVersionUID = 1L;

	@Column(name = FieldConstants.ANSWER)
    private String answer;

    @Column(name = FieldConstants.DISPLAY_ORDER)
    private int displayOrder;

    @Column(name = FieldConstants.IS_DEFAULT)
    private boolean isDefault;
    
    @Column(name = FieldConstants.VALUE)
    private int value;
    
    @Column(name = FieldConstants.CULTURE_VALUE)
    private String cultureValue;
    
    @Column(name = FieldConstants.CULTURE_ID)
    private Long cultureId;
    
}