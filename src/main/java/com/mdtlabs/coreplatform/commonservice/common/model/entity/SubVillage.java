package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * <p>
 * The SubVillage class represents a sub village entity with various attributes such as name, code, and
 * associations with other entities like Village, Country, District, and Chiefdom.
 * </p>
 */
@Entity
@Data
@EqualsAndHashCode(callSuper = false)
@Table(name = TableConstants.TABLE_SUB_VILLAGE)
@NoArgsConstructor
public class SubVillage extends BaseEntity {

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CODE)
    private String code;

    @Column(name = FieldConstants.TYPE)
    private String type;
    
    @Column(name = FieldConstants.VILLAGE_ID)
    private Long villageId;
    
    @Column(name = FieldConstants.COUNTRY_ID)
    private Long countryId;

    @Column(name = FieldConstants.DISTRICT_ID)
    private Long districtId;

    @Column(name = FieldConstants.CHIEFDOM_ID)
    private Long chiefdomId;

    public SubVillage(String name, String code, String type, Long villageId, Long countryId, Long districtId, Long chiefdomId) {
        this.name = name;
        this.code = code;
        this.type = type;
        this.villageId = villageId;
        this.countryId = countryId;
        this.districtId = districtId;
        this.chiefdomId = chiefdomId;
    }

    public SubVillage(String name, Long villageId, Long countryId, Long districtId, Long chiefdomId) {
        this.name = name;
        this.villageId = villageId;
        this.countryId = countryId;
        this.districtId = districtId;
        this.chiefdomId = chiefdomId;
    }
}

