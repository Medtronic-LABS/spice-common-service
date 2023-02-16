package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.List;

@Data
public class OperatingUnitDetailsDTO {
	private Long id;
	private String name;
	private Long tenantId;
	private List<UserOrganizationDTO> users;
	private ParentOrganizationDTO account;

}