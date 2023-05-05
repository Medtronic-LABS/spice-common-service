package com.mdtlabs.coreplatform.common.model.entity.spiceconnect;

import javax.persistence.Entity;
import javax.persistence.Table;

import lombok.Data;

import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;

@Data
@Entity
@Table(name = "Khis_Values")
public class KhisValues extends BaseEntity {
    public KhisValues() {

    }

    private Long id;

    private String name;

    private String value;

}
