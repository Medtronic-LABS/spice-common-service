package com.mdtlabs.coreplatform.common.model.entity.spice;

import lombok.Data;

import java.io.Serializable;

@Data
public class MentalHealthDetails implements Serializable {
    
    private Long questionId;

    private Long answerId;

    private int displayOrder;

    private int score;

}
