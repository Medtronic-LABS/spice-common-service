package com.mdtlabs.coreplatform.common.constants.cfr;

import java.util.List;

/**
 * <p>
 * Constants for CFR service classes.
 * </p>
 *
 * @author Vishwaeaswaran M
 */
public class CfrConstants {

    private CfrConstants() {
    }
    
    public static final String CFR = "cfr";
    public static final String DHIS = "DHIS";
    public static final String READER = "READER";
    public static final String IDENTITY_IAM = "IAM";
    public static final String EH = "EH";
    public static final String USER = "user";
    public static final String APPLICATION_NAME = "applicationName";
    public static final String PERMANENT_REGISTER = "PermanentRegister";
    public static final String DAILY_REGISTER = "DailyRegister";
    public static final String PATIENT_STATUS_REPORY = "PatientStatusReport";
    public static final String DATE_FORMAT_UTC = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    public static final String DIAGNOSIS_REGEX_PATTERN = "[^a-zA-Z0-9, ()-]";
    public static final String COMMA_SPACE = ", ";
    public static final String SINGLE_DIGIT_FORMAT = "0.#";
    public static final String KEY_REGEX = "[^a-zA-Z0-9.]*";
    public static final String SPACE_REGEX = "\\s+";
    public static final String NUMBER_REGEX = "\\D+";
    public static final String CONTENT_TYPE_HEADER = "Content-Type";
    public static final String CONTENT_DISPOSITION_HEADER = "Content-Disposition";
    public static final String SPREAD_SHEET_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument"
            + ".spreadsheetml.sheet";
    public static final String ATTACHMENT_FILE = "attachment; filename=";
    public static final String LAST_BP_CHECK_DATE = "lastBpCheckDate";
    public static final String LAST_GLUCOSE_CHECK_DATE = "lastGlucoseCheckDate";
    public static final String START_TIME_STAMP = " 00:00:00.000";
    public static final String END_TIME_STAMP = " 23:59:59.999";
    public static final String XLSX_EXTENSION = ".xlsx";
    public static final String SCREENED_PATIENT_REPORT = "Screened Patients Report";
    public static final String ENROLLED_PATIENT_REPORT = "Enrolled Patients Report";
    public static final String ASSESSMENT_PATIENT_REPORT = "Assessment Patient Report";
    public static final String PRESCRIPTION_MEDICATION_REPORT = "Prescription Medication Report";
    public static final String FIRST_NAME = "First Name";
    public static final String LAST_NAME = "Last Name";
    public static final String PHONE = "Phone";
    public static final String GENDER = "Gender";
    public static final String AGE = "Age";
    public static final String HEIGHT = "Height";
    public static final String WEIGHT = "Weight";
    public static final String COUNTY = "County";
    public static final String SUB_COUNTY = "Sub County";
    public static final String BMI = "BMI";
    public static final String DOB = "DOB";
    public static final String CONFIRM_DIAGNOSIS = "Confirm Diagnosis";
    public static final String HTN_ON_TREATMENT = "HTN On Treatment";
    public static final String DBM_ON_TREATMENT = "DBM On Treatment";
    public static final String SYSTOLIC_1 = "Systolic 1";
    public static final String SYSTOLIC_2 = "Systolic 2";
    public static final String DIASTOLIC_1 = "Diastolic 1";
    public static final String DIASTOLIC_2 = "Diastolic 2";
    public static final String PULSE_1 = "Pulse 1";
    public static final String PULSE_2 = "Pulse 2";
    public static final String RBS = "RBS";
    public static final String FBS = "FBS";
    public static final String HBA1C = "HBA1C";
    public static final String POST_MEAL = "Post Meal";
    public static final String REFER_ASSESSMENT = "Referred For Further Assessment";
    public static final String CREATED_AT = "Created At";
    public static final String LANDMARK = "Landmark";
    public static final String PROVISIONAL_DIAGNOSIS = "Provisional Diagnosis";
    public static final String PROGRAM_ID = "Program ID";
    public static final String CVD_RISK_LEVEL = "CVD Risk Level";
    public static final String ENROLLMENT_DATE = "Enrollment Date";
    public static final String BP_CHECK_FREQUENCY = "BP Check Frequency";
    public static final String BG_CHECK_FREQUENCY = "BG Check Frequency";
    public static final String LAST_ASSESSMENT_DATE = "Last Assessment Date";
    public static final String ASSESSMENT_TYPE = "Assessment Type";
    public static final String LAST_BP_CHECK = "Last BP Check Date";
    public static final String LAST_BG_CHECK = "Last BG Check Date";
    public static final String SINCE_LAST_BP = "Days Since Last BP";
    public static final String SINCE_LAST_BG = "Days Since Last BG";
    public static final String SITE_NAME = "Site Name";
    public static final String AKOMAPA_ID = "Akomapa Id";
    public static final String MEDICATION_NAME = "Medication Name";
    public static final String BRAND_NAME = "Brand Name";
    public static final String CLASSIFICATION_NAME = "Classification Name";
    public static final String DOSAGE_FORM_NAME = "Dosage Form Name";
    public static final String DOSAGE_STRENGTH = "Dosage Strength";
    public static final String DOSAGE_UNIT = "Dosage Unit";
    public static final String DOSAGE_FREQUENCY = "Dosage Frequency";
    public static final String PRESCRIPTION_DURATION = "Prescription Duration";
    public static final String PRESCRIPTION_FILL_DATE = "Prescription Fill Date";
    public static final String PRESCRIPTION_CREATED_AT = "Prescription Created At";
    public static final String PRESCRIPTION_UPDATED_AT = "Prescription Updated At";
    public static final String STRING_DATA = "String";
    public static final String INTEGER_DATA = "Integer";
    public static final String DOUBLE_DATA = "Double";
    public static final String FLOAT_DATA = "Float";
    public static final String DATE_DATA = "Date";
    public static final String BOOLEAN_DATA = "Boolean";
    public static final String GROUP_ID = "groupId"; 
    public static final String IS_UNSURE = "isUnsure";
    public static final String DM = "DM";
    public static final String HTN = "HTN";
    public static final int DUPLICATE_PROFILE_MIN_SIZE = 2;
    public static final String HYPERTENSION = "Hypertension";
    public static final String DIABETES = "Diabetes";
    public static final String CAMEL_CASE_FIRST_NAME = "firstName";
    public static final String CAMEL_CASE_LAST_NAME = "lastName";
    public static final String CAMEL_CASE_MIDDLE_NAME = "middleName";
    public static final String CAMEL_CASE_PHONE_NUMBER = "phoneNumber";
    public static final String CAMEL_CASE_AGE = "age";
    public static final String CAMEL_CASE_GENDER = "gender";
    public static final String CAMEL_CASE_PHONE_NUMBER_CATEGORY = "phoneNumberCategory";
    public static final String VILLAGE = "village";
    public static final String CAMEL_CASE_LANDMARK = "landmark";
    public static final String CAMEL_CASE_SUB_COUNTY = "subCountyName";
    public static final String CAMEL_CASE_NATIONAL_ID = "nationalId";
    public static final String NAME = "name";
    public static final String SCREENING_COUNT = "Screening Count";
    public static final String ROLE = "Role";
    public static final String ENROLLMENT_COUNT = "Enrollment Count";
    public static final String MEDICAL_REVIEW_COUNT = "MedicalReview Count";
    public static final String BG_ASSESSMENT_COUNT = "Bg Assessment Count";
    public static final String BP_ASSESSMENT_COUNT = "Bp Assessment Count";
    public static final String EMAIL = "Email";
    public static final String USER_PERFORMANCE_REPORT = "User Performance Report";
    public static final List<String> NOT_INVOLVED_ROLES 
        = List.of("RED_RISK_USER", "EMR_SITE_ADMIN", "EMR_QUICKSIGHT_SPICE_ADMIN", "EMR_QUICKSIGHT_TC_ADMIN", "EMR_SITE_USER", "SITE_ADMIN");
    public static final String SPICE = "SPICE";
    public static final String NEXT_MEDICAL_REVIEW_DATE = "Next Medical Review Date";
    public static final String NUTRITION_LIFESTYLE_COUNT = "Nutrition Lifestyle Count";
    public static final String LAB_TEST_COUNT = "Lab test Count";
    public static final String PRESCRIPTION_COUNT = "Prescription Count";
    public static final String NEXT_BP_ASSESSMENT_DATE = "Next BP Assessment Date";
    public static final String NEXT_BG_ASSESSMENT_DATE = "Next BG Assessment Date";
}