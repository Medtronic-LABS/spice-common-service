package com.mdtlabs.coreplatform.common.constants.fhir;

/**
 * <p>
 * Constants for FHIR service classes.
 * </p>
 *
 * @author Yogeshwaran M
 */
public class FhirConstants {



    private FhirConstants() {

    }

    public static final String DEDUPLICATION_ID = "deduplicationId";
    public static final String STRING = "String";
    public static final String MESSAGE_ORIGIN = "messageOrigin";
    public static final String SPICE_TO_FHIR = "spiceToFhir";
    public static final String SPICE_MESSAGE_LOG = "SPICE message request:";
    public static final String QUEUE_MESSAGE_LOG = "Queue message request:";
    public static final String QUEUE_SUCCESS_MESSAGE = "Message produced successfully with result : \n";
    public static final String TYPE_NOT_NULL_MESSAGE = "Type should not be null";
    public static final String SHA_256 = "SHA-256";
    public static final String NO_SUCH_ALGORITHM = "No such algorithm Exception occurred : \n";
    public static final String FHIR_ENROLLMENT_DATA="Fhir-Enrollment data:";
    public static final String ENROLLMENT_DATA="Enrollment_Data";
    public static final String FHIR_ASSESSMENT_DATA="In AssessmentServiceImpl, Fhir data :";
}
