package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.util.List;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = TableConstants.TABLE_HEALTH_FACILITY)
public class HealthFacility extends TenantBaseEntity {

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.TYPE)
    private String type;

    @Column(name = FieldConstants.PHU_FOCAL_PERSON_NAME)
    private String phuFocalPersonName;

    @Column(name = FieldConstants.PHU_FOCAL_PERSON_NUMBER)
    private String phuFocalPersonNumber;

    @Column(name = FieldConstants.ADDRESS)
    private String address;

    @Column(name = FieldConstants.DISTRICT_ID)
    private Long districtId;

    @Column(name = FieldConstants.CHIEFDOM_ID)
    private Long chiefdomId;

    @Column(name = FieldConstants.CITY_ID)
    private Long cityId;

    @Column(name = FieldConstants.LATITUDE)
    private String latitude;

    @Column(name = FieldConstants.LONGITUDE)
    private String longitide;

    @Column(name = FieldConstants.POSTAL_CODE)
    private String postalCode;

    @Column(name = FieldConstants.LANGUAGE)
    private String language;

    @ManyToOne
    @JoinColumn(name = FieldConstants.COUNTRY_ID)
    private Country country;

    @ManyToMany 
    @JoinTable(name = TableConstants.MERGE_TABLE_HF_VILLAGE, joinColumns = {
        @JoinColumn(name= FieldConstants.HEALTH_FACILITY_ID)}, inverseJoinColumns = {
            @JoinColumn(name = FieldConstants.VILLAGE_ID)
        })
    private List<Village> linkedVillages;

}
