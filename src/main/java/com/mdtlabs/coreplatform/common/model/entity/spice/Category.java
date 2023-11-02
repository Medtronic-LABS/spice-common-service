package com.mdtlabs.coreplatform.common.model.entity.spice;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;

import lombok.Data;

@Entity
@Table(name = TableConstants.TABLE_CATEGORY)
@Data
public class Category extends BaseEntity implements Serializable{

    private static final long serialVersionUID = 1L;
    
    public Category() {
    }
    
    public Category(String name) {
        this.name = name;
    }
    
    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.DISPLAY_ORDER)
    private int displayOrder;
}