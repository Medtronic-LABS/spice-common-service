package com.mdtlabs.coreplatform.common.util;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.mdtlabs.coreplatform.common.util.StringUtil.concatString;
import static com.mdtlabs.coreplatform.common.util.StringUtil.constructListFromGroupOfString;
import static com.mdtlabs.coreplatform.common.util.StringUtil.constructString;
import static com.mdtlabs.coreplatform.common.util.StringUtil.getObjectValueAsString;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.TestConstants;
import com.nimbusds.jose.shaded.json.parser.ParseException;

/**
 * <p>
 * StringUtilTest class used to test all possible positive
 * and negative cases for all methods and conditions used in StringUtil class.
 * </p>
 *
 * @author Jaganathan created on Apr 3, 2023
 */
@ExtendWith(MockitoExtension.class)
public class StringUtilTest {
    @InjectMocks
    private StringUtil stringUtil;

    @Test
    @DisplayName("GetObjectValueAsNull Test")
    void getObjectValueAsNullTest() {
        //given
        String value = Constants.EMPTY;
        Object object = null;
        //then
        String result = getObjectValueAsString(object);
        Assertions.assertEquals(value, result);
        Assertions.assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("GetObjectWithEmpty Test")
    void getObjectValueWithEmpty() {
        //given
        Object object = new Object();
        //then
        String result = getObjectValueAsString(object);
        Assertions.assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("GetObjectValueWithString Test")
    void getObjeectValueWithString() {
        //given
        String string = Constants.NAME;
        String value = Constants.EMPTY + string;
        Object object = string;
        //then
        String result = getObjectValueAsString(object);
        Assertions.assertEquals(value, result);
    }

    @Test
    @DisplayName("GetObjectValueWithInteger Test")
    void getObjeectValueWithInteger() {
        //given
        Integer integer = TestConstants.TEN;
        String value = Constants.EMPTY + integer;
        Object object = integer;
        //then
        String result = getObjectValueAsString(object);
        Assertions.assertEquals(value, result);
    }

    @Test
    @DisplayName("GetObjectValueWithLong Test")
    void getObjeectValueWithLong() {
        //given
        Long id = TestConstants.ONE;
        String value = Constants.EMPTY + id;
        Object object = id;
        //then
        String result = getObjectValueAsString(object);
        Assertions.assertEquals(value, result);
    }

    @Test
    @DisplayName("GetObjectValueWithDouble Test")
    void getObjeectValueWithDouble() {
        //given
        Double objectDouble = 32.3d;
        String value = Constants.EMPTY + objectDouble;
        Object object = objectDouble;
        //then
        String result = getObjectValueAsString(object);
        Assertions.assertEquals(value, result);
    }

    @Test
    @DisplayName("GetObjectVAlueWithFloat Test")
    void getObjeectValueWithFloat() {
        //given
        Float objectFloat = 32.3f;
        String value = Constants.EMPTY + objectFloat;
        Object object = objectFloat;
        //then
        String result = getObjectValueAsString(object);
        Assertions.assertEquals(value, result);
    }

    @Test
    @DisplayName("GetObjectValueWithBoolean Test")
    void getObjeectValueWithBoolean() {
        //given
        Boolean objectBoolean = Constants.BOOLEAN_TRUE;
        String value = Constants.EMPTY + "1";
        Object object = objectBoolean;
        //then
        String result = getObjectValueAsString(object);
        Assertions.assertEquals(value, result);
        //given
        objectBoolean = Constants.BOOLEAN_FALSE;
        value = Constants.EMPTY + Constants.ZERO;
        object = objectBoolean;
        //then
        result = getObjectValueAsString(object);
        Assertions.assertEquals(value, result);

    }

    @Test
    @DisplayName("ConstructString Test")
    void constructStringTest() {
        //given
        String value = "construct String args";
        //then
        String result = constructString("construct", "String", "args");
        Assertions.assertEquals(value, result);
    }

    @Test
    @DisplayName("ConcatString Test")
    void concatStringTest() {
        //given
        String value = "concatstringargs";
        //then
        String result = concatString("concat", "string", "args");
        Assertions.assertEquals(value, result);
    }

    @Test
    @DisplayName("ConstructListOfStrings Test")
    void constructListOfString() {
        //given
        List<String> list = List.of("Construct", "List", "of", "string");
        //then
        List<String> result = constructListFromGroupOfString("Construct", "List", "of", "string");
        Assertions.assertEquals(list, result);
        Assertions.assertEquals(list.size(), result.size());
    }

    @Test
    void convertToDateStringTest() {
        String response = stringUtil.convertToDateString(null);
        Assertions.assertEquals(null, response);
    }

    @Test
    void convertToDateStringTestDate() {
        String response = stringUtil.convertToDateString(new Date());
        Assertions.assertNotNull(response);
    }

    @Test
    void getDateStringTest() {
        String response = stringUtil.getDateString(new Date());
        Assertions.assertNotNull(response);
    }

    @Test
    void getDateStringNullTest() {
        String response = stringUtil.getDateString(null);
        Assertions.assertEquals(null, response);
    }

    @Test
    void getDateStringExceptionTest() {
        String response = stringUtil.getDateString(new Date(), "dfttt");
        Assertions.assertEquals(null, response);
    }

    @Test
    void getFormattedDateStringNullTest() {
        String response = stringUtil.getFormattedDateString(new Date().toString(), Constants.JSON_DATE_FORMAT);
        Assertions.assertEquals(null, response);
    }

    @Test
    void getFormattedDateStringTestException() {
        String response = stringUtil.getFormattedDateString(null, "dfttt");
        Assertions.assertEquals(null, response);
    }

    @Test
    void getCommaSepratedValuesTest() {
        String response = stringUtil.getCommaSepratedValues(List.of("one", "two"));
        Assertions.assertNotNull(response);
        Assertions.assertEquals("one,two", response);
    }

    @Test
    void getCommaSepratedValuesNullTest() {
        String response = stringUtil.getCommaSepratedValues(null);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(Constants.EMPTY, response);
    }

    @Test
    void convertTimeDoubleToStringTest() {
        String response = stringUtil.convertTimeDoubleToString(8.5);
        Assertions.assertNotNull(response);
        Assertions.assertEquals("08:30", response);

    }

    @Test
    void convertTimeDoubleToStringTestNull() {
        String response = stringUtil.convertTimeDoubleToString(8.2);
        Assertions.assertNotNull(response);
        Assertions.assertEquals("8.2", response);
    }

    @Test
    void parseEmailTemplateNullTest() {
        String response = stringUtil.parseEmailTemplate(null, Map.of());
        Assertions.assertEquals(null, response);
    }

    @Test
    void parseEmailTemplateNullTestvalue() {
        String response = stringUtil.parseEmailTemplate(null, null);
        Assertions.assertEquals(null, response);
    }

    @Test
    void parseEmailTemplateTest() {
        String response = stringUtil.parseEmailTemplate("{{name}}", Map.of("name", "Test"));
        Assertions.assertEquals("Test", response);
    }

}
