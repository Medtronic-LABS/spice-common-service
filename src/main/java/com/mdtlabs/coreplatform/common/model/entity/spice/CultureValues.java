package com.mdtlabs.coreplatform.common.model.entity.spice;

import java.util.Map;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;

import lombok.Data;

@Data
@Entity
@Table(name = TableConstants.TABLE_CULTURE_VALUES)
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
public class CultureValues extends BaseEntity{
    
    @Column(name = FieldConstants.FORM_DATA_ID)
    private long formDataId;
    
    @Column(name = FieldConstants.FORM_NAME)
    private String formName;
    
    @Column(name = FieldConstants.CULTURE_ID)
    private long cultureId;
    
    @Column(name = FieldConstants.CULTURE_VALUE)
    private String cultureValue;
    
    @Column(name = FieldConstants.JSON_CULTURE_VALUE, columnDefinition = "jsonb")
    @Type(type = "jsonb")
    private Object jsonCultureValue;
    
}
