package com.mdtlabs.coreplatform.common.constants.connect;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * Constants for SPICE-CONNECT service classes.
 * </p>
 *
 * @author Jaganathan R
 *
 */
public class ConnectConstants {

    private ConnectConstants() {

    }

    public static final String EMPTY = "";
    public static final String REPORT_TYPE = "MOH-740";
    public static final String KEY_REGEX = "[^a-zA-Z0-9.]*";
    public static final String VALUE_REGEX = "[.][0-9]+$";
    public static final String PERCENT_REGEX = "[.%]";
    public static final String HBA1C = "% that met HbA1c target (< 7%)";
    public static final String ZERO = "0";
    public static final String GENDER_MALE = "Male";
    public static final String GENDER_FEMALE = "Female";
    public static final String MALE_ID = "apVangnj8Pu";
    public static final String FEMALE_ID = "D2UbiPw82MT";
    public static final String CHILD = "0-5 Years";
    public static final String TEEN = "6-18 Years";
    public static final String YOUNG = "19-35 Years";
    public static final String ADULT = ">=36 Years";
    public static final List<String> AGE_TYPE = List.of(CHILD, TEEN, YOUNG, ADULT);
    public static final String HTN_CHILD = "0-18 Years";
    public static final String HTN_TEEN = "19-35 Years";
    public static final String HTN_YOUNG = "36-60 Years";
    public static final String HTN_ADULT = ">60 Years";
    public static final List<String> AGE_HTN = List.of(HTN_CHILD, HTN_TEEN, HTN_YOUNG, HTN_ADULT);
    public static final String TOTAL_WITH_HTN = "Total with HTN";
    public static final String  TYPE_ONE_DIABETES = "Total no. with Type 1 Diabetes";
    public static final String TYPE_TWO_DIABETES = "Total with Type 2";
    public static final String DATA_VALUES = "dataValues";
    public static final String AUTHORIZATION = "Authorization";
    public static final String KHIS_URL = "http://3.110.60.250:8080/api/29/dataValueSets";
    public static final String SUCCESS = "SUCCESS";
    public static final String VALUE = "value";
    public static final String WARNING = "WARNING";
    public static final String KHIS_MESSAGE = "Data successfully pushed to KHIS";
    public static final String COLON = ":";

    public static final String FEMALE_CHILD_ID = "CqQ1ygLs1da";
    public static final String FEMALE_TEEN_ID = "soatLiyC0hl";
    public static final String FEMALE_YOUNG_ID = "e2yE2r4ZDws";
    public static final String FEMALE_ADULT_ID = "vU8yRo9VeEs";
    public static final String MALE_CHILD_ID = "T1JehtXWCEc";
    public static final String MALE_TEEN_ID = "wfCFvsXyhdO";
    public static final String MALE_YOUNG_ID = "TIPTWimzps4";
    public static final String MALE_ADULT_ID = "jlVcj54yIcZ";
    public static final Map<String, String> HTN_MALE = Map.of(HTN_CHILD, "NlT0I50dN67",
            HTN_TEEN,"saSYPxWEOmn", HTN_YOUNG, "Bo4HFIkFkbE", HTN_ADULT, "mmm5cao7Vv0");
    public static final Map<String, String> HTN_FEMALE = Map.of(HTN_CHILD, "K5T2S23CfwJ",
            HTN_TEEN, "eGdZnhkJDNt", HTN_YOUNG, "eKWR4Cpt5Va", HTN_ADULT, "gMezd52sICY");
    public static final Map<String, String> TYPE_2_MALE = Map.of(HTN_CHILD, "NlT0I50dN67",
            HTN_TEEN,"saSYPxWEOmn", HTN_YOUNG, "Bo4HFIkFkbE", HTN_ADULT, "mmm5cao7Vv0");
    public static final Map<String, String> TYPE_2_FEMALE = Map.of(HTN_CHILD, "K5T2S23CfwJ",
            HTN_TEEN, "eGdZnhkJDNt", HTN_YOUNG, "eKWR4Cpt5Va", HTN_ADULT, "gMezd52sICY");
    public static final Map<String, String> TYPE_MAP_FEMALE = Map.of(CHILD, FEMALE_CHILD_ID,
            TEEN, FEMALE_TEEN_ID, YOUNG, FEMALE_YOUNG_ID, ADULT, FEMALE_ADULT_ID);
    public static final Map<String, String> TYPE_MAP_MALE = Map.of(CHILD, MALE_CHILD_ID,
            TEEN, MALE_TEEN_ID, YOUNG, MALE_YOUNG_ID, ADULT, MALE_ADULT_ID);
    public static final String WARNING_RESPONSE = "Khis Logger for Warning response";
    public static final String SUCCESS_RESPONSE = "Khis Logger for Success response";
    public static final String OK = "OK";
    public static final long FIFTEEN = 15;

}
