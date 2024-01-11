package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

@Data
public class OrganiationDTO {

    private Long id;

	private Long formDataId;

	private String name;

	private Long sequence;

	private Long tenantId;
}
