package com.mdtlabs.coreplatform.common.model.dto.spice;

import lombok.Data;
import org.springframework.validation.annotation.Validated;

import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

@Data
@Validated
public class LabTestResultRangeRequestDTO extends CommonRequestDTO implements Serializable {

    /**
     * 
     */
    private static final long serialVersionUID = 5972366800870662104L;

    private Long labTestResultId;

    @Valid
    private transient List<LabTestResultRangeDTO> labTestResultRanges;

}
