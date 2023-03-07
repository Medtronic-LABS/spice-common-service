package com.mdtlabs.coreplatform.common.model.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;

import lombok.Data;

/**
 * <p>
 * This class is an entity for culture.
 * </p>
 * 
 * @author Karthick M created on Jun 20, 2022
 *
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_CULTURE)
public class Culture extends BaseEntity {
    
    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CODE)
    private String code;

    public Culture(Long id) {
        super(id);
    }
    
    public Culture() {
    }
    
}
