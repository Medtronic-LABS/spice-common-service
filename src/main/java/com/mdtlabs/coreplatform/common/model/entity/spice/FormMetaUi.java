package com.mdtlabs.coreplatform.common.model.entity.spice;

import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.annotations.Type;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;

import lombok.Data;

@Data
@Entity
@Table(name = TableConstants.TABLE_FORM_META_UI)
public class FormMetaUi extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    @Column(name = FieldConstants.FORMNAME)
    private String formName;

    @Column(name = FieldConstants.COMPONENTS)
    @Type(type = "jsonb")
    private List<Map<String, Object>> components;

}
