package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.SuiteAccess;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;

import lombok.Data;

@Data
public class UserRequestDTO {

    private Long id;

    private String firstName;

    private String middleName;

    private String lastName;

    private String gender;

    private String phoneNumber;

    private String username;

    private String countryCode;

    private List<Long> roleIds;

    private Long tenantId;

    private List<Long> villageIds;

    private List<Village> villages;

    private Country country;
    
}
