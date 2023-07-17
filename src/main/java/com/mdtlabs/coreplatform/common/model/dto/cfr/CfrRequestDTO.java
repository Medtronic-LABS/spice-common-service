package com.mdtlabs.coreplatform.common.model.dto.cfr;

import java.util.List;

import javax.validation.constraints.NotNull;

import com.mdtlabs.coreplatform.common.ErrorConstants;
import com.mdtlabs.coreplatform.common.util.cfr.DuplicateProfileInfo;

import lombok.Data;

/**
 * <p>
 * Request Data transfer object for the request parameters.
 * </p>
 *
 * @author Vishwaeaswaran M.
 */
@Data
public class CfrRequestDTO {

    private Long id;
    private String key;
    private String searchTerm;
    private int limit;
    private int skip;
    private Long countryId;
    private Long operatingUnitId;
    private Long accountId;
    private Long siteId;
    private Long tenantId;
    private Boolean isRoleRemoved;
    private String reportType;
    private String date;
    private String month;
    private String year;
    private List<String> genders;
    private String fromDate;
    private String toDate;
    private Boolean dbmDiagnosis;
    private Boolean htnDiagnosis;
    private Boolean referAssessment;
    private Boolean provisionalDiagnosis;
    private List<Long> siteTenants;
    private List<Long> removedSites;
    private String username;
    private Boolean isQuicksightRoleRemove;
    private Boolean isQuicksightRoleAssign;

    @NotNull(message = ErrorConstants.GROUP_ID_NOT_NULL, groups = { DuplicateProfileInfo.class })
    private Long groupId;
    @NotNull(message = ErrorConstants.MAIN_TRACKER_ID_NOT_NULL, groups = { DuplicateProfileInfo.class })
    private Long mainPatientTrackId;
    @NotNull(message = ErrorConstants.SUSPECTED_TRACKER_ID_NOT_NULL, groups = { DuplicateProfileInfo.class })
    private Long suspectedPatientTrackId;
    @NotNull(message = ErrorConstants.IS_UNSURE_NOT_NULL, groups = { DuplicateProfileInfo.class })
    private Boolean isSuspectedDuplicateUnsure;
    @NotNull(message = ErrorConstants.IS_DIFFERENT_NOT_NULL, groups = { DuplicateProfileInfo.class })
    private Boolean isSuspectedDuplicateDifferent;
    private Boolean isUnsure;
}