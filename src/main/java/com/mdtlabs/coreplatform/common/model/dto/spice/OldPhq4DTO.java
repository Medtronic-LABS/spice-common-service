package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

import java.util.List;

@Data
public class OldPhq4DTO {

    private String phq4_risk_level;

    private int phq4_score;

    private List<OldMentalHealthDTO> phq4_mental_health;
	
}
