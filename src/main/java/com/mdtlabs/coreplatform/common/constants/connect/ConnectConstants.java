package com.mdtlabs.coreplatform.common.constants.connect;

import java.util.List;

/**
 * <p>
 * Constants for SPICE-CONNECT service classes.
 * </p>
 *
 * @author Jaganathan R
 *
 */
public final class ConnectConstants {

    private ConnectConstants() {

    }

    public static final String EMPTY = "";
    public static final String REPORT_TYPE = "MOH-740";
    public static final String KEY_REGEX = "[^a-zA-Z0-9.]*";
    public static final String VALUE_REGEX = "[.][0-9]+$";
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
    public static final String TYPE_TWO_DIABETES = "Total no. with Type 2 Diabetes";
    public static final String DATA_VALUES = "dataValues";
    public static final String AUTHORIZATION = "Authorization";
    public static final String KHIS_URL = "http://3.110.60.250:8080/api/29/dataValueSets";
    public static final String SUCCESS = "Success";
    public static final String VALUE = "value";
    public static final String WARNING = "WARNING";
    public static final String KHIS_MESSAGE = "Successfully Data pushed to KHIS.";
    public static final String COLON = ":";

}
