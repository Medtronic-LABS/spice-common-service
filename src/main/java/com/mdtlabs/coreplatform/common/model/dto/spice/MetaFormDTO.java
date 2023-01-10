package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import lombok.Data;

@Data
public class MetaFormDTO {
	private Long id;
	private String formName;
	private List components;
}
