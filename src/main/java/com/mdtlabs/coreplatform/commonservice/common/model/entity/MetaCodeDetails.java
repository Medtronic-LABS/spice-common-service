package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * This is a entity class for Metacode details.
 * 
 * @author Karthick M created On 05 Mar 2024
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = TableConstants.TABLE_META_CODE_DETAILS)
public class MetaCodeDetails extends BaseEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = FieldConstants.ID)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = FieldConstants.NAME)
    private String name;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = FieldConstants.CODES, columnDefinition = "jsonb")
    private List<Code> codes; 

    @Column(name = FieldConstants.TEXT)
    private String text;

    @Column(name = FieldConstants.FORM_NAME)
    private String formName;

    @Column(name = FieldConstants.FORM_DATA_ID)
    private String formDataId;


    @Data
    public static class Code implements Serializable{

        private String code;

        private String system;

        private String display; 
    } 

}
