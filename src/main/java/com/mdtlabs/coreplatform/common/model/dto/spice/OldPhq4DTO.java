package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import com.mdtlabs.coreplatform.common.model.entity.spice.MentalHealthDetails;

import lombok.Data;

@Data
public class OldPhq4DTO {

    private String phq4_risk_level;

    private int phq4_score;

    private List<OldMentalHealthDTO> phq4_mental_health;
	
}
