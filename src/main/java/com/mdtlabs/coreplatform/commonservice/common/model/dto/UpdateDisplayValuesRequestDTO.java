package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.Map;

import com.mdtlabs.coreplatform.commonservice.common.ErrorConstants;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * <p>
 * This class is used to encapsulate the data transfer object for updating
 * country display values
 * </p>
 * 
 *  @author Innoventes
 *
 */
@Data
public class UpdateDisplayValuesRequestDTO {

    @NotNull(message = ErrorConstants.COUNTRY_ID_CANNOT_BE_NULL)
    private Long id;

    @NotNull(message = ErrorConstants.DISPLAY_VALUES_CANNOT_BE_NULL)
    private Map<String, Object> displayValues;
}
