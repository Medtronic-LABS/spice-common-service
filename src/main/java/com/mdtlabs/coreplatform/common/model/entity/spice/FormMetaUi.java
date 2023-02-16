package com.mdtlabs.coreplatform.common.model.entity.spice;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import lombok.Data;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.List;
import java.util.Map;

@Data
@Entity
@Table(name = TableConstants.TABLE_FORM_META_UI)
public class FormMetaUi extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    @Column(name = FieldConstants.FORMNAME)
    private String formName;

    @Column(name = FieldConstants.COMPONENTS)
    @Type(type = "jsonb")
    private transient List<Map<String, Object>> components;

}
