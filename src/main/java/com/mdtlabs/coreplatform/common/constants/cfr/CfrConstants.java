package com.mdtlabs.coreplatform.common.constants.cfr;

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
    public static final String EH = "EH";
    public static final String PERMANENT_REGISTER = "PermanentRegister";
    public static final String DAILY_REGISTER = "DailyRegister";
    public static final String DATE_FORMAT_UTC = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    public static final String DIAGNOSIS_REGEX_PATTERN = "[^a-zA-Z0-9, ()-]";
    public static final String COMMA_SPACE = ", ";
}