package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import javax.persistence.Column;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;

import lombok.Data;

/**
 * <p>
 * This class is an Request DTO class for device details.
 * </p>
 *
 * @author Prabu created on 16 Feb 2023
 */
@Data
public class DeviceDetailsDTO {
    
    private Long id;
    
    private Long createdBy = getUserValue();
    
    private Long updatedBy = getUserValue();
    
    @CreationTimestamp
    private Date createdAt;
    
    @UpdateTimestamp
    private Date updatedAt;
    
    private boolean isActive;
    
    private boolean isDeleted;
    
    private String name;

    private String type;
    
    private String model;

    private String version;

    private String aesKey;

    private String deviceId;
    
    private Long userId;
    
    private Long tenantId;

    private String rsaPublicKey;

    private String rsaPrivateKey;

    private String authTag;
    
    private Date lastLoggedIn;
    
    private String refId;
    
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
