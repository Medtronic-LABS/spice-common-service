package com.mdtlabs.coreplatform.common.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.common.Constants;

/**
 * <p>
 * DateUtilTest class used to test all possible positive
 * and negative cases for all methods and conditions used in DateUtil
 * class.
 * </p>
 *
 * @author Nandhakumar Karthikeyan created on Feb 9, 2023
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DateUtilTest {

    @Test
    void daysSincePastTest() {
        Long response = DateUtil.daysSincePast(new Date());
        Assertions.assertEquals(0L, response);
    }

    @Test
    void daysSincePastNullTest() {
        Long response = DateUtil.daysSincePast(null);
        Assertions.assertEquals(0L, response);
    }

    @Test
    void yearsSincePastTest() {
        Integer response = DateUtil.yearsSincePast(new Date());
        Assertions.assertEquals(Constants.ZERO, response);
    }

    @Test
    void yearsSincePastNullTest() {
        Integer response = DateUtil.yearsSincePast("12/12/2002");
        Assertions.assertEquals(20, response);
    }

    @Test
    void yearsSincePastBlankTest() {
        Integer response = DateUtil.yearsSincePast("");
        Assertions.assertEquals(0, response);
    }

    @Test
    void getEndOfDay() {
        String response = DateUtil.getEndOfDay();
        Assertions.assertNotNull(response);
    }

    @Test
    void getStartOfDay() {
        String response = DateUtil.getStartOfDay("+02:00");
        Assertions.assertNotNull(response);
    }

    @Test
    void getEndOfDayTest() {
        String response = DateUtil.getEndOfDay("+02:00");
        Assertions.assertNotNull(response);
    }

    @Test
    void getStartOfDayTest() {
        String response = DateUtil.getStartOfDay();
        Assertions.assertNotNull(response);
    }

    @Test
    void formatDateTest() {
        Date dateResponse = DateUtil.formatDate("12-12-2020", Constants.JSON_DATE_FORMAT);
        Assertions.assertEquals(null, dateResponse);
    }

    @Test
    void formatDateNullTest() {
        Date dateResponse = DateUtil.formatDate("12-12-2020", null);
        Assertions.assertEquals(null, dateResponse);
    }

    @Test
    void formatDateTestDate() {
        Date dateResponse = DateUtil.formatDate(new Date(), Constants.JSON_DATE_FORMAT);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(new Date().getClass(), dateResponse.getClass());
    }

    @Test
    void formatDateTestNewDate() {
        Date dateResponse = DateUtil.formatDate(new Date());
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(Date.class, dateResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDate() {
        Date dateResponse = DateUtil.getTreatmentPlanFollowupDate(Constants.WEEK, 2);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(Date.class, dateResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDay() {
        Date dateResponse = DateUtil.getTreatmentPlanFollowupDate(Constants.DAY, 2);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(Date.class, dateResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDayEmpty() {
        Date dateResponse = DateUtil.getTreatmentPlanFollowupDate("", 2);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(Date.class, dateResponse.getClass());
    }

    @Test
    void getDateDiffInMinutesNullTest() {
        Long response = DateUtil.getDateDiffInMinutes(null, null);
        Assertions.assertEquals(0L, response);
    }

    @Test
    void getDateDiffInMinutesNullTests() {
        Long response = DateUtil.getDateDiffInMinutes(new Date(), null);
        Assertions.assertEquals(0L, response);
    }

    @Test
    void getDateDiffInMinutesTest() {
        Long response = DateUtil.getDateDiffInMinutes(new Date(), new Date());
        Assertions.assertEquals(0L, response);
    }

    @Test
    void addDateTest() {
        Date dateResponse = DateUtil.addDate(new Date(), 2);
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void getDiffYears() {
        Integer dateResponse = DateUtil.getDiffYears(new Date(), new Date());
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void subtractDates() {
        Date dateResponse = DateUtil.subtractDates(new Date(), 2);
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void getDateField() {
        Integer dateResponse = DateUtil.getDateField(new Date(), 0);
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void getDayOfWeek() {
        Date dateResponse = DateUtil.getDayOfWeek(0);
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void formatDateString() {
        Date formatDate = DateUtil.formatDate(new Date().toString());
        Assertions.assertEquals(null, formatDate);
    }

    @Test
    void getHoursFromString() {
        Float response = DateUtil.getHoursFromString("10");
        Assertions.assertNotNull(response);
    }

    @Test
    void getCurrentDay() {
        Date response = DateUtil.getCurrentDay();
        Assertions.assertNotNull(response);
    }

    @Test
    void getPreviousWeekStartDate() {
        Date response = DateUtil.getPreviousWeekStartDate();
        Assertions.assertNotNull(response);
    }

    @Test
    void getFirstDayOfWeek() {
        Date response = DateUtil.getFirstDayOfWeek();
        Assertions.assertNotNull(response);
    }

    @Test
    void getDiffInMinutes() {
        Long response = DateUtil.getDiffInMinutes(new Date(), new Date());
        Assertions.assertNotNull(response);
    }

    @Test
    void getDiffInHours() {
        Long response = DateUtil.getDiffInHours(new Date(), new Date());
        Assertions.assertNotNull(response);
    }

    @Test
    void getYearDiff() {
        Integer response = DateUtil.getYearDiff(new Date());
        Assertions.assertNotNull(response);
    }

    @Test
    void isDayOnFuture() {
        boolean response = DateUtil.isDayOnFuture("2012-12-12");
        Assertions.assertFalse(response);
    }

    @Test
    void isSameDate() {
        boolean response = DateUtil.isSameDate(new Date(), new Date());
        Assertions.assertTrue(response);
    }

    @Test
    void isDifferentDate() throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        boolean response = DateUtil.isSameDate(new Date(), formatter.parse("12/03/2023"));
        Assertions.assertFalse(response);
    }

    @Test
    void getWeeks() throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        int weeks = DateUtil.getWeeks(formatter.parse("12/03/2023"));
        Assertions.assertTrue(weeks > 16);
    }
}
