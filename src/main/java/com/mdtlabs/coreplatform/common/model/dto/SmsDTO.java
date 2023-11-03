package com.mdtlabs.coreplatform.common.model.dto;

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
	
	private long tenantId;
	
	private Long formDataId;
	
	private long notificationId;

	public SmsDTO(String body, String toPhoneNo, String userName, long tenantId, Long formDataId, long notificationId) {
		this.body = body;
		this.toPhoneNo = toPhoneNo;
		this.userName = userName;
		this.tenantId = tenantId;
		this.formDataId = formDataId;
		this.notificationId = notificationId;
	}

	public SmsDTO() {
	}

    public SmsDTO(String userName, String body, String toPhoneNo, Long tenantId, Long formDataId) {
        super();
        this.userName = userName;
        this.body = body;
        this.toPhoneNo = toPhoneNo;
        this.tenantId = tenantId;
        this.formDataId = formDataId;
    }

}
