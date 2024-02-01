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
 * The Village class represents a village entity with various attributes such as name, code, and
 * associations with other entities like Country, District, Chiefdom, and HealthFacility.
 * </p>
 */
@Entity
@Data
@Table(name = TableConstants.TABLE_VILLAGE)
@NoArgsConstructor
public class Village extends BaseEntity {

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CODE)
    private String code;

    @Column(name = FieldConstants.TYPE)
    private String type;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = FieldConstants.COUNTRY_ID)
    private Country country;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = FieldConstants.DISTRICT_ID)
    private District district;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = FieldConstants.CHIEFDOM_ID)
    private Chiefdom chiefdom;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = FieldConstants.HEALTH_FACILITY_ID)
    private HealthFacility healthFacility;
}
