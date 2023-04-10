package com.mdtlabs.coreplatform.common.util;

import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.only;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpEntity;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.entity.spice.GlucoseLog;

/**
 * <p>
 * CommonUtilTest class used to test all possible positive
 * and negative cases for all methods and conditions used in CommonUtil
 * class.
 * </p
 *
 * @author Nandhakumar Karthikeyan created on Feb 9, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CommonUtilTest {

    @InjectMocks
    CommonUtil commonUtil;

    @Test
    void toLongTest() {
        long response = commonUtil.toLong("77");
        Assertions.assertNotNull(response);
        Assertions.assertEquals(77l, response);
    }

    @Test
    void toLongNumericTest() {
        long response = commonUtil.toLong("test");
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0l, response);
    }

    @Test
    void toIntegerTest() {
        long response = commonUtil.toInteger("77");
        Assertions.assertNotNull(response);
        Assertions.assertEquals(77, response);
    }

    @Test
    void toIntegerNumericTest() {
        long response = commonUtil.toInteger(null);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0, response);
    }

    @Test
    void getListOfLongValues() {
        List<Long> response = commonUtil.getListOfLongValues("1,2,3");
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response.isEmpty());
    }

    @Test
    void getListOfIntValues() {
        List<Integer> response = commonUtil.getListOfIntValues("1,2,3");
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response.isEmpty());
    }

    @Test
    void getListOfLongValuesNullTest() {
        List<Long> response = commonUtil.getListOfLongValues(null);
        Assertions.assertEquals(null, response);
    }

    @Test
    void getListOfIntValuesNullTest() {
        List<Integer> response = commonUtil.getListOfIntValues(null);
        Assertions.assertEquals(null, response);

    }

    @Test
    void isNumeric() {
        Boolean response = commonUtil.isNumeric(null);
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response);
    }

    @Test
    void getCurrentEntity() {
        MockedStatic<UserContextHolder> userContextHolder = mockStatic(UserContextHolder.class);
        UserDTO userDTO = new UserDTO();
        userContextHolder.when(UserContextHolder::getUserDto).thenReturn(userDTO);

        HttpEntity<String> response = commonUtil.getCurrentEntity();
        userContextHolder.close();
    }

    @Test
    void isNotNull() {
        Boolean response = commonUtil.isNotNull(null);
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response);
    }

    @Test
    void getListOfStringValues() {
        List<String> response = commonUtil.getListOfStringValues("test,test1");
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response.isEmpty());
    }

    @Test
    void getListOfStringValuesTest() {
        List<String> response = commonUtil.getListOfStringValues(null);
        Assertions.assertEquals(null, response);
    }

    @Test
    void getRoundedValue() {
        Double response = commonUtil.getRoundedValue(8.30);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(08.30, response);
    }

    @Test
    void getCurrentTimeStamp() {
        String response = commonUtil.getCurrentTimeStamp();
        Assertions.assertNotNull(response);
    }

    @Test
    void convertTimeStringToDouble() {
        Double response = commonUtil.convertTimeStringToDouble("8.50");
        Assertions.assertNotNull(response);
        Assertions.assertEquals(8.5, response);
    }

    @Test
    void createPagination() {
        int response = commonUtil.createPagination(10, 20);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(1.0, response);
    }

    @Test
    void createPaginationTest() {
        int response = commonUtil.createPagination(0, 10);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0.0, response);
    }

    @Test
    void validatePatientSearchData() {
        Boolean response = commonUtil.validatePatientSearchData(List.of("123"));
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response);
    }

    @Test
    void validateEmail() {
        Boolean response = commonUtil.validateEmail("test@gmail.com");
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response);

    }

    @Test
    void validatePhoneNumber() {
        Boolean response = commonUtil.validatePhoneNumber("8989898989");
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response);

    }

    @Test
    void isValidSearchData() {
        Boolean response = commonUtil.isValidSearchData("ane", Constants.EMAIL_REGEX);
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response);
    }

    @Test
    void isValidSearchDataTest() {
        Boolean response = commonUtil.isValidSearchData("", Constants.EMAIL_REGEX);
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response);
    }

    @Test
    void isGlucoseLogGiven() {
        GlucoseLog glucoseLog = new GlucoseLog();
        glucoseLog.setGlucoseValue(2.30);
        glucoseLog.setHba1c(3.30);
        Boolean response = commonUtil.isGlucoseLogGiven(glucoseLog);
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response);

    }

    @Test
    void isGlucoseLogGivenNull() {
        Boolean response = commonUtil.isGlucoseLogGiven(null);
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response);
    }

    @Test
    void isGlucoseLogGivenTest() {
        GlucoseLog glucoseLog = new GlucoseLog();
        glucoseLog.setGlucoseValue(null);
        glucoseLog.setHba1c(3.30);
        Boolean response = commonUtil.isGlucoseLogGiven(glucoseLog);
        Assertions.assertNotNull(response);
        Assertions.assertTrue(response);
    }

    @Test
    void isGlucoseLogGivenNullValueTest() {
        GlucoseLog glucoseLog = new GlucoseLog();
        glucoseLog.setGlucoseValue(null);
        glucoseLog.setHba1c(null);
        Boolean response = commonUtil.isGlucoseLogGiven(glucoseLog);
        Assertions.assertNotNull(response);
        Assertions.assertFalse(response);
    }


}
