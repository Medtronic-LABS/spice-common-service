package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Slim profile for Program Organizer (PO) users returned to the SK creation/edit dropdown,
 * filtered by union (village).
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProgramOrganizerUserSummaryDTO {

    private Long id;

    private String firstName;

    private String lastName;

    private String gender;

    private String phoneNumber;

    private String username;

    private String email;

    private List<VillageDTO> villages;
}
