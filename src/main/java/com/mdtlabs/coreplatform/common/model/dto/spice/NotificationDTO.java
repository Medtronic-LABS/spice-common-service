package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

@Data
public class NotificationDTO {
	
	private Long id;
	
	private String toEmail;

	private String ccEmails;

	private String subject;

	private String body;

	private String status;


}
