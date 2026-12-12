package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * One option of the Shasthya Kormi form's Program Organizer (PO) dropdown, filtered by union
 * (village): only what the dropdown shows and saves.
 * </p>
 *
 * <p>
 * Kept lean on purpose, like {@link ShasthyaKormiLinkStatusDTO} for the PO form's SK picker: no
 * phone number, email, username, gender or unions, which the dropdown never uses and which would
 * otherwise reach the browser for every PO in the selected unions.
 * </p>
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProgramOrganizerUserSummaryDTO {

    private Long id;

    private String firstName;

    private String lastName;
}
