package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

import java.util.Date;

/**
 * <p>
 * This is a DTO class for Householdmember entity.
 * </p>
 *
 * @author Gopinath Created on Feb 14, 2024.
 */
@Data
public class HouseholdMemberDTO {

    private String id;
    private String name;
    private String householdId;
    private String phoneNumber;
    private String phoneNumberCategory;
    private String nationalId;
    private String gender;
    private String householdRelationship;
    private Date dateOfBirth;

}
