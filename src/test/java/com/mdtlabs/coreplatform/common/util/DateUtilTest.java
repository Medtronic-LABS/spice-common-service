package com.mdtlabs.coreplatform.common.util;

import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Date;
import java.util.TimeZone;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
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
public class DateUtilTest {
    @InjectMocks
    private DateUtil dateUtil;

    @Test
    void daysSincePastTest() {
        long response = dateUtil.daysSincePast(new Date());
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0l, response);
    }

    @Test
    void daysSincePastNullTest() {
        long response = dateUtil.daysSincePast(null);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0l, response);
    }

    @Test
    void yearsSincePastTest() {
        int response = dateUtil.yearsSincePast(new Date());
        Assertions.assertNotNull(response);
        Assertions.assertEquals(Constants.ZERO, response);
    }

    @Test
    void yearsSincePastNullTest() {
        int response = dateUtil.yearsSincePast("12/12/2002");
        Assertions.assertNotNull(response);
        Assertions.assertEquals(20, response);
    }

    @Test
    void yearsSincePastBlankTest() {
        int response = dateUtil.yearsSincePast("");
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0, response);
    }

    @Test
    void getEndOfDay() {
        String response = dateUtil.getEndOfDay();
        Assertions.assertNotNull(response);
    }

    @Test
    void getStartOfDay() {
        String response = dateUtil.getStartOfDay("+02:00");
        Assertions.assertNotNull(response);
    }

    @Test
    void getEndOfDayTest() {
        String response = dateUtil.getEndOfDay("+02:00");
        Assertions.assertNotNull(response);
    }

    @Test
    void getStartOfDayTest() {
        String response = dateUtil.getStartOfDay();
        Assertions.assertNotNull(response);
    }

    @Test
    void formatDateTest() {
        Date dateResponse = dateUtil.formatDate("12-12-2020", Constants.JSON_DATE_FORMAT);
        Assertions.assertEquals(null, dateResponse);
    }

    @Test
    void formatDateNullTest() {
        Date dateResponse = dateUtil.formatDate("12-12-2020", null);
        Assertions.assertEquals(null, dateResponse);
    }

    @Test
    void formatDateTestDate() {
        Date dateResponse = dateUtil.formatDate(new Date(), Constants.JSON_DATE_FORMAT);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(new Date().getClass(), dateResponse.getClass());
    }

    @Test
    void formatDateTestNewDate() {
        Date dateResponse = dateUtil.formatDate(new Date());
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(new Date().getClass(), dateResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDate() {
        Date dateResponse = dateUtil.getTreatmentPlanFollowupDate(Constants.WEEK, 2);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(new Date().getClass(), dateResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDay() {
        Date dateResponse = dateUtil.getTreatmentPlanFollowupDate(Constants.DAY, 2);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(new Date().getClass(), dateResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDayEmpty() {
        Date dateResponse = dateUtil.getTreatmentPlanFollowupDate("", 2);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(new Date().getClass(), dateResponse.getClass());
    }

    @Test
    void getDateDiffInMinutesNullTest() {
        long response = dateUtil.getDateDiffInMinutes(null, null);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0l, response);
    }

    @Test
    void getDateDiffInMinutesNullTests() {
        long response = dateUtil.getDateDiffInMinutes(new Date(), null);
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0l, response);
    }

    @Test
    void getDateDiffInMinutesTest() {
        long response = dateUtil.getDateDiffInMinutes(new Date(), new Date());
        Assertions.assertNotNull(response);
        Assertions.assertEquals(0l, response);
    }

    @Test
    void addDateTest() {
        Date dateResponse = dateUtil.addDate(new Date(), 2);
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void getDiffYears() {
        int dateResponse = dateUtil.getDiffYears(new Date(), new Date());
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void subtractDates() {
        Date dateResponse = dateUtil.subtractDates(new Date(), 2);
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void getDateField() {
        int dateResponse = dateUtil.getDateField(new Date(), 0);
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void getDayOfWeek() {
        Date dateResponse = dateUtil.getDayOfWeek(0);
        Assertions.assertNotNull(dateResponse);
    }

    @Test
    void formatDateString() {
        Date formatDate = dateUtil.formatDate(new Date().toString());
        Assertions.assertEquals(null, formatDate);
    }

    @Test
    void getHoursFromString() {
        float response = dateUtil.getHoursFromString("10");
        Assertions.assertNotNull(response);
    }

    @Test
    void getCurrentDay() {
        Date response = dateUtil.getCurrentDay();
        Assertions.assertNotNull(response);
    }

    @Test
    void getPreviousWeekStartDate() {
        Date response = dateUtil.getPreviousWeekStartDate();
        Assertions.assertNotNull(response);
    }

    @Test
    void getFirstDayOfWeek() {
        Date response = dateUtil.getFirstDayOfWeek();
        Assertions.assertNotNull(response);
    }

    @Test
    void getDiffInMinutes() {
        long response = dateUtil.getDiffInMinutes(new Date(), new Date());
        Assertions.assertNotNull(response);
    }

    @Test
    void getDiffInHours() {
        long response = dateUtil.getDiffInHours(new Date(), new Date());
        Assertions.assertNotNull(response);
    }

}
