package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;

/**
 * This is DTO class for patient lifestyle entity
 */
@Data
public class LifestyleDTO {

    private String comments;

    private String lifestyle;

    private String lifestyleType;

    private String lifestyleAnswer;

    public LifestyleDTO(String comments, String lifestyle, String lifestyleType, String lifestyleAnswer) {
        this.comments = comments;
        this.lifestyle = lifestyle;
        this.lifestyleType = lifestyleType;
        this.lifestyleAnswer = lifestyleAnswer;
    }

    public LifestyleDTO() {}



}
