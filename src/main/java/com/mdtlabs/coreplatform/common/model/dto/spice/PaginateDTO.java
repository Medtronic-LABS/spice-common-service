package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.Map;

@Data
public class PaginateDTO {

	private String searchTerm;

	private int limit;

	private int skip;

	private Map<String, String> sort;
}
