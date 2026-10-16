package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.mdtlabs.coreplatform.commonservice.common.audit.RestrictAudit;

/**
 * Patient status rows are a high-churn workflow projection of FHIR encounters; they are excluded
 * from audit (UHIS-2977).
 */
class PatientStatusAuditRestrictionTest {

    @Test
    void patientStatusIsRestrictedFromAudit() {
        assertTrue(PatientStatus.class.isAnnotationPresent(RestrictAudit.class));
    }
}
