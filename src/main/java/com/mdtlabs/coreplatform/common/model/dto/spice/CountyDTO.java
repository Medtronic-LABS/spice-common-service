package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

import lombok.Data;

/**
 * This class is an Data transfer object for County Entity.
 * 
 * @author Niraimathi S created on 17 Feb 2023
 *
 */
@Data
public class CountyDTO {
	
    private long id;
	
    private String name;

    private int displayOrder;
    
    private Long countryId;
}
