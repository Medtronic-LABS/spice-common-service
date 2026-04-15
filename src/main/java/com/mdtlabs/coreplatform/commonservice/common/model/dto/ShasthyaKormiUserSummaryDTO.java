package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Slim profile for Shasthya Kormi users returned to program/field organizers (e.g. static user data).
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ShasthyaKormiUserSummaryDTO {

    private Long id;

    private String firstName;

    private String lastName;

    private String gender;

    private String phoneNumber;

    private String username;

    private String email;

    private List<VillageDTO> villages;
}
