package com.mdtlabs.coreplatform.common.model.entity.spice;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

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
