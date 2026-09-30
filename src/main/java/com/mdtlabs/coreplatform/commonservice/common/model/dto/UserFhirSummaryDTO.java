package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Slim user profile keyed by FHIR Practitioner id for assessment-history enrichment.
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserFhirSummaryDTO {

    /** Internal (admin/user-service) numeric user id, distinct from {@link #fhirId}. */
    private Long id;

    private String fhirId;

    private String firstName;

    private String lastName;

    private String roleName;

    /** Role code (e.g. SHASTIYA_KORMI), distinct from {@link #roleName} display label. */
    private String roleCode;
}
