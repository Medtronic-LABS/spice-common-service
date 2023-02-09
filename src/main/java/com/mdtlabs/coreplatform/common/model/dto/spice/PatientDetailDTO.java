package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

/**
 * This class contains fields needed for patient details. It is an DTO for
 * Patient entity.
 * 
 * @author Niraimathi S created on Feb 07, 2023
 *
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientDetailDTO {
    private Long id;

    private String nationalId;

    private String firstName;

    private String middleName;

    private String lastName;

    private String gender;

    private Date dateOfBirth;

    private Integer age;

    private Boolean isPregnant;

    private String phoneNumber;

    private String phoneNumberCategory;

    private Long countryId;

    private Long countyId;

    private Long subCountyId;

    private Long siteId;

    private String landmark;

    private String occupation;

    private String levelOfEducation;

    private String insuranceStatus;

    private String insuranceType;

    private String insuranceId;

    private String otherInsurance;

    private boolean isSupportGroup;

    private String supportGroup;

    private boolean isRegularSmoker;

    private Long programId;

    private String initial;

    private String otherIdType;

    private String languages;

    private String ethnicity;

    private String idType;

    private String otherLanguages;

    private boolean lote;

    private String homeMedicalDevices;

    private long emrNumber;

    private long zipCode;

    private String patientStatus;

    private String siteName;

    private Date enrollmentDate;

    private Long virutualId;

    private Float height;

    private Float weight;

    private Float bmi;

    private Long patientTrackId;
}