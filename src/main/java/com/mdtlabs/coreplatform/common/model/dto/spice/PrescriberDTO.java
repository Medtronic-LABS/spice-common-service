package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import lombok.Data;

@Data
public class PrescriberDTO {
	
    private  String firstName;
    
	private  String lastName;
    
    private  String countryCode;
	
    private  String phoneNumber;
	
    private  Date lastRefillDate;
	
    private  long lastRefillVisitId;

}
