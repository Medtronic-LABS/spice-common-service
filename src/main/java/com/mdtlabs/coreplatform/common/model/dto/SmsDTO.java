package com.mdtlabs.coreplatform.common.model.dto;

import lombok.Data;

@Data
public class SmsDTO {

	String body;
	String subject;
	String toPhoneNo;
	String formName;
	String userName;
	long tenantId;
	long formDataId;
	long notificationId;

	public SmsDTO(String toPhoneNo, String userName, long tenantId, long formDataId, long notificationId) {
		this.toPhoneNo = toPhoneNo;
		this.userName = userName;
		this.tenantId = tenantId;
		this.formDataId = formDataId;
		this.notificationId = notificationId;
	}

	public SmsDTO() {
	}

}
