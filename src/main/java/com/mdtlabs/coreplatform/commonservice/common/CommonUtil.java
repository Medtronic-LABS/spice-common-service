package com.mdtlabs.coreplatform.commonservice.common;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;

import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.util.StringUtil;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * <p>
 * Common utils for date diff, data validation etc.
 * </p>
 * 
 * @author Vigneshkumar created on Jun 30, 2022
 *
 */
@NoArgsConstructor(access= AccessLevel.PRIVATE)
public class CommonUtil {

    /**
     * Used to check null condition
     *
     * @param pObj - object to be checked
     * @return boolean - true or false on null check
     */
    public static boolean isNull(Object... pObj) {
        Boolean isNull = false;
        if (pObj == null) {
            isNull = true;
        } else {
            for (Object lObj : pObj) {
                if (lObj == null) {
                    isNull = true;
                } else if (lObj instanceof String string) {
                    isNull = string.trim().equals(Constants.EMPTY);
                } else if (lObj instanceof Collection<?> collection) {
                    isNull = collection.isEmpty();
                } else if (lObj instanceof Map<?, ?> map) {
                    isNull = map.size() == Constants.ZERO;
                } else {
                    isNull = false;
                }
                if (Boolean.TRUE.equals(isNull)) {
                    break;
                }
            }
        }
        return isNull;
    }

    /**
     * Used to check not null condition
     *
     * @param pObj - object to be checked
     * @return boolean - true or false on null check
     */
    public static boolean isNotNull(Object... pObj) {
        return !isNull(pObj);
    }

    /**
     * Used to get list of comma separeted string values.
     *
     * @param commaSepratedValues - input string
     * @return List<String> - list of string values
     */
    public static List<String> getListOfStringValues(String commaSepratedValues) {
        List<String> listOfValues = null;
        if (!isNull(commaSepratedValues)) {
            listOfValues = Arrays.asList(commaSepratedValues.split(Constants.SEPARATOR));
        }
        return listOfValues;
    }


    /**
     * This method is used to get rounded value
     * 
     * @param value     - input value
     * @param precision - number of digits to round off
     * @return double - rounded off value
     */
    public static double getRoundedValue(double value, int precision) {
        try {
            int scale = (int) Math.pow(10, precision);
            return (double) Math.round(value * scale) / scale;
        } catch (Exception ex) {
            return value;
        }
    }

    /**
     * This method is used to get rounded value
     * 
     * @param value - input value
     * @return double - rounded off value
     */
    public static double getRoundedValue(double value) {
        return getRoundedValue(value, Constants.ONE);
    }

    /**
     * Used to get current time stamp
     * 
     * @return String - timestamp
     */
    public static String getCurrentTimeStamp() {
        return new SimpleDateFormat(Constants.CURRENT_TIMESTAMP_DATE_FORMAT).format(new Date());
    }

    /**
     * Used to convert time from string to double
     * 
     * @param time - input time string
     * @return Double - converted double value
     */
    public static Double convertTimeStringToDouble(String time) {
        return Double.parseDouble(time.replace(":30", ".5").replace(":00", ".0"));
    }

    /**
     * <p>
     * Get the logged in employee from the spring {@code SecurityContextHolder} and
     * construct the string with format '[employeId - employeeCompanyId]'.
     * </p>
     *
     * @return String - Logged in employee as string with format '[employeId -
     *         employeeCompanyId]'.
     */
    public static String getLoggedInEmployeeLog() {
        UserDTO user = getLoggedInUser();
        String userId = String.valueOf(user.getId());
        String username = user.getUsername();
        
        return StringUtil.constructString(Constants.OPEN_BRACKET, userId, Constants.HYPHEN, username,
                Constants.CLOSE_BRACKET);
    }

    /**
     * <p>
     * Get the logged in employee from the spring
     * </p>
     *
     * @return UserDTO - Logged in employee object.
     */
    public static UserDTO getLoggedInUser() {
        return Objects.isNull(UserContextHolder.getUserDto()) ? new UserDTO() : UserContextHolder.getUserDto();
    }

    /**
     * <p>
     * This method returns the http entity for the current user This entity is used
     * across for calling rest services
     * </p>
     * 
     * @return HttpEntity<String> - current entity
     */
    public static HttpEntity<String> getCurrentEntity() {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.AUTHORIZATION,
                StringUtil.concatString(Constants.BEARER, UserContextHolder.getUserDto().getAuthorization()));
        return new HttpEntity<>(headers);
    }

    /**
     * This method is used to create pagination
     * 
     * @param count            - size of entity
     * @param gridDisplayValue - grid display value
     * @return int - pagination
     */
    public static int createPagination(int count, int gridDisplayValue) {
        int totalPageNumber = count / gridDisplayValue;
        int remainder = count % gridDisplayValue;
        return (remainder == Constants.ZERO) ? (totalPageNumber + Constants.ZERO) : (totalPageNumber + Constants.ONE);
    }

    /**
     * Validate the given string has only letters and numbers
     * 
     * @param values
     * @return Boolean
     */
    public static boolean validatePatientSearchData(List<String> values) {
        return values.stream()
                .allMatch(value -> (!Objects.isNull(value) && !value.isEmpty() && !Pattern.matches(Constants.PATIENT_SEARCH_REGEX, value)));
    }

    /**
     * Validate the email
     * 
     * @param email
     * @return Boolean
     */
    public static boolean validateEmail(String email) {
        Pattern pattern = Pattern.compile(Constants.EMAIL_REGEX);
        Matcher matcher = pattern.matcher(email);
        return matcher.matches();
    }

    /**
     * Validate the phone number for all country formats
     * 
     * @param phoneNo
     * @return Boolean
     */
    public static boolean validatePhoneNumber(String phoneNo) {
        Pattern pattern = Pattern.compile(Constants.PHONE_NUMBER_REGEX);
        Matcher matcher = pattern.matcher(phoneNo);
        return matcher.matches();
    }

    /**
     * To get the user auth token
     * 
     * @return String
     */
    public static String getAuthToken() {
        return Constants.BEARER + UserContextHolder.getUserDto().getAuthorization();
    }

    /**
     * To get the user client
     * 
     * @return String
     */
    public static String getClient() {
        return UserContextHolder.getUserDto().getClient();
    }


    /**
     * Validate the given string with the given regex
     * 
     * @param searchTerm
     * @param searchRegex
     * @return Boolean
     */
    public static boolean isValidSearchData(String searchTerm, String searchRegex) {
        boolean isMatches = true;
                if(StringUtils.isNotBlank(searchTerm)) {
                        Pattern pattern = Pattern.compile(searchRegex);
            Matcher matcher = pattern.matcher(searchTerm);
            isMatches = !matcher.matches();
        }
        return isMatches;
    }

    /**
     * Checks whether the text is alphabet or not
     *
     * @param searchText String
     * @return Boolean
     */
    public static boolean isAllAlphabetic(String searchText) {
        if (searchText.isEmpty()) {
            return false;
        }
        return searchText.chars().allMatch(Character::isLetter);
    }

    /**
     * Checks whether the text is numeric or not
     *
     * @param searchText String
     * @return Boolean
     */
    public static boolean isAllNumeric(String searchText) {
        if (searchText.isEmpty()) {
            return false;
        }
        return searchText.chars().allMatch(Character::isDigit);
    }

}
