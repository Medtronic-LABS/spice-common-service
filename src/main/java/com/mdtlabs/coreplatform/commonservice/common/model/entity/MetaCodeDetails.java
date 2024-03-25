package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serializable;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/**
 * This is a entity class for Metacode details.
 * 
 * @author Karthick M created On 05 Mar 2024
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_META_CODE_DETAILS)
public class MetaCodeDetails implements Serializable {
    
    @Id
    @Column(name = FieldConstants.ID)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CODE)
    private String code;

    @Column(name = FieldConstants.SYSTEM)
    private String system;

    @Column(name = FieldConstants.DISPLAY)
    private String display;

}

