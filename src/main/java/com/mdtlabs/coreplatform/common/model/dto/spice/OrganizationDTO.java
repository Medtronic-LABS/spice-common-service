package com.mdtlabs.coreplatform.common.model.dto.spice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.User;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OrganizationDTO {
	public OrganizationDTO(Organization organization, List<User> users, List<String> roles, Boolean isSiteOrganization) {
		super();
		this.organization = organization;
		this.users = users;
		this.roles = roles;
		this.isSiteOrganization = isSiteOrganization;
	}
	
	public OrganizationDTO() {
	}
	
    private Organization organization;
    private List<User> users;
    private List<String> roles;
    private boolean isSiteOrganization;
    
    private Long formDataId;
    
    private String formName;

    private String name;

    private Long sequence;

    private Long parentOrganizationId;
    
    private Long id;
    
    private Long tenantId;
    
    private Long createdBy = getUserValue();

    private Long updatedBy  = getUserValue();

    private Date createdAt;

    private Date updatedAt;

    private boolean isActive;

    private boolean isDeleted;
    
    /**
     * This method is used to get user value
     * 
     * @return String - user value
     */
    @JsonIgnore
    public long getUserValue() {
        if (null != UserContextHolder.getUserDto()) {
            return UserContextHolder.getUserDto().getId();
        }
        return Constants.ZERO;
    }
}
