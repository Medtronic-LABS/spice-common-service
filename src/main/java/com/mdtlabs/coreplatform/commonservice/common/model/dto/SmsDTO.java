package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

/**
 *
 * This is an DTO cotaining necessary fields to SMS entity.
 * 
 * @author Niraimathi S created on Feb 08, 2023
 *
 */
@Data
public class SmsDTO {
	private String body;
	
	private String subject;
	
	private String toPhoneNo;
	
	private String formName;
	
	private String userName;
	
	private Long tenantId;
	
	private Long formDataId;
	
	private Long notificationId;

	public SmsDTO(String toPhoneNo, String userName, long tenantId, long formDataId, long notificationId) {
		this.toPhoneNo = toPhoneNo;
		this.userName = userName;
		this.tenantId = tenantId;
		this.formDataId = formDataId;
		this.notificationId = notificationId;
	}

	public SmsDTO() {
	}

    public SmsDTO(String body, String toPhoneNo, Long tenantId, Long formDataId, String userName) {
        super();
        this.body = body;
        this.toPhoneNo = toPhoneNo;
        this.tenantId = tenantId;
        this.formDataId = formDataId;
        this.userName = userName;
    }

}
