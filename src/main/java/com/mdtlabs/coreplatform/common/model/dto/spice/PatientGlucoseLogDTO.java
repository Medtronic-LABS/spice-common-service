package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class PatientGlucoseLogDTO {
    
    private long total;

	private int limit;

	private int skip;

	private List<GlucoseLogDTO> glucoseLogList;

	private GlucoseLogDTO latestGlucoseLog;

	private List<Map<String, Object>> glucoseThreshold;
}
