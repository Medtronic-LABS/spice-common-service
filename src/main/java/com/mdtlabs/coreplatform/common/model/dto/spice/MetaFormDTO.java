package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.List;

@Data
public class MetaFormDTO {
	private Long id;
	private String formName;
	private List components;
}
