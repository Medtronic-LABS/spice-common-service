package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

/**
 * This is an DTO class for Account entity.
 * 
 * @author Niraimathi S
 *
 */
@Data
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class AccountDTO {
    private Long id;
    
    private String name;
    
    private int maxNoOfUsers;
    
    private Date updatedAt;
    
    private Long tenantId;
    
    private CountryDTO country;
    
    private String status;
}
