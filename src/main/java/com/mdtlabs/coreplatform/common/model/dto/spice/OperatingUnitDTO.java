package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import javax.persistence.Column;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

import lombok.Data;

@Data
public class OperatingUnitDTO {
	
    private Long id;
	
    private String name;
	
    private Long tenantId;
	
    private ParentOrganizationDTO account;
	
    private Long countryId;
    
}