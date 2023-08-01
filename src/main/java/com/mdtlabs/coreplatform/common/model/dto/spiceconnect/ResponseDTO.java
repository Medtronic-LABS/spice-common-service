package com.mdtlabs.coreplatform.common.model.dto.spiceconnect;

import java.util.List;

import lombok.Data;


@Data
public class ResponseDTO {

    private String importType;

    private String status;

    private String description;

    private List<Object> conflicts;

    private boolean isDataSetComplete;

}
