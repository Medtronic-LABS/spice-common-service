package com.mdtlabs.coreplatform.common.model.dto.spice;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PatientBpLogsDTO {
	
	private long total;

	private int limit;

	private int skip;

	private List<BpLogDTO> bpLogList;

	private BpLogDTO latestBpLog;

	private Map<String, Integer> bpThreshold;
    
}
