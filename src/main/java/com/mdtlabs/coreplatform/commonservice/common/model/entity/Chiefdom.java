package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.NoArgsConstructor;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * <p>
 * The Chiefdom class represents a chiefdom entity with properties such as name, code, country, and
 * district.
 * </p>
 */
@Entity
@Table(name = TableConstants.TABLE_CHIEFDOM)
@Data
@NoArgsConstructor
public class Chiefdom extends TenantBaseEntity {

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CODE)
    private String code;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = FieldConstants.COUNTRY_ID)
    private Country country;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = FieldConstants.DISTRICT_ID)
    private District district;

    public Chiefdom(String name) {
        this.name = name;
    }

    public Chiefdom(String name, String code, Country country, District district) {
        this.name = name;
        this.code = code;
        this.country = country;
        this.district = district;
    }
}
