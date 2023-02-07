package com.mdtlabs.coreplatform.common.model.entity.spice;

import java.io.Serializable;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

/**
 * <p>
 * Bp log details is used to handle bp log details information.
 * </p>
 * 
 * @author VigneshKumar created on Jun 30, 2022
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BpLogDetails implements Serializable{
    
    private static final long serialVersionUID = 1L;

	@NotNull
    private Integer systolic;

    @NotNull
    private Integer diastolic;

    private Integer pulse;

    public BpLogDetails(@NotNull Integer systolic, @NotNull Integer diastolic, Integer pulse) {
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.pulse = pulse;
    }

    public BpLogDetails() {}



}
