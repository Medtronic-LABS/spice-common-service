package com.mdtlabs.coreplatform.commonservice.common;

import lombok.NoArgsConstructor;

/**
 * <p>
 * The ErrorConstants class contains a list of constant error messages used in a Java application.
 * </p>
 */
@NoArgsConstructor
public class ErrorConstants {

    public static final String TENANT_ID_NOT_NULL = "Tenant Id should not be null";
    public static final String SAME_PASSWORD = "New password cannot be same as old password";
    public static final String ERROR_USERNAME_PASSWORD_BLANK = "No Username and / or Password Provided";
    public static final String ERROR_INVALID_USER = "Invalid credentials";
    public static final String ERROR_ACCOUNT_DISABLED = "Disabled Account";
    public static final String ERROR_INVALID_ATTEMPTS = "Account locked due to multiple invalid login attempts.";
    public static final String INFO_USER_NOT_EXIST = "Username does not exist : ";
    public static final String INFO_USER_PASSWORD_NOT_MATCH = "Password doesn't match for the user : ";
    public static final String EXCEPTION_TOKEN_UTILS = "Exception occurred while loading token utils";
    public static final String INVALID_USER_ERROR = "{ \"error\": \"Invalid User\"}";
    public static final String LOGIN_ERROR = "Login Error ";
    public static final String ERROR_JWE_TOKEN = "Error while creating jwe token ";
    public static final String TOKEN_EXPIRED = "Token expired";
    public static final String EXCEPTION_DURING_TOKEN_UTIL = "Exception occurred while loading token utils";
    public static final String RESOLVER_ERROR = "Error message construction using resolver Error Message";
    public static final String LINK_EXPIRED = "Link has expired.";
    public static final String ERROR_USER_DOESNT_ROLE = "You don't have a permission. Please contact administrator";
    public static final String PASSWORD_NOT_EXIST = "Password not set for the user";
    public static final String INVALID_CLIENT = "Invalid client";
    public static final String REQUEST_NOT_EMPTY = "Request should not be empty.";
    public static final String LABTEST_NOT_FOUND = "No LabTest found for this ID - ";
    public static final String INVALID_REQUEST = "Invalid request.Unable to process.";

    //File
    public static final String INVALID_DATA = "The data is invalid";
    public static final String INVALID_FILE = "The provided file is invalid";
}
