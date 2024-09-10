package com.mdtlabs.coreplatform.commonservice.common.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mdtlabs.coreplatform.commonservice.common.Constants;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DateUtilTest {

    @Test
    void daysSincePastTest() {
        Long response = DateUtil.daysSincePast(new Date());
        Assertions.assertEquals(0L, response);
    }

    @Test
    void daysSincePastInWeeks() {
        Long response = DateUtil.daysSincePastInWeeks((new Date()));
        Assertions.assertNotNull(response);

        response = DateUtil.daysSincePastInWeeks(null);
        Assertions.assertEquals(0L, response);
    }

    @Test
    void daysSincePastInMonths() {
        Long response = DateUtil.daysSincePastInMonths((new Date()));
        Assertions.assertNotNull(response);

        response = DateUtil.daysSincePastInMonths(null);
        Assertions.assertEquals(0L, response);
    }

    @Test
    void daysSincePastNullTest() {
        Long response = DateUtil.daysSincePast(null);
        Assertions.assertEquals(0L, response);
    }

    @Test
    void getCalendarDiff() {
        Integer calenderDiff = DateUtil.getCalendarDiff(new Date(), new Date(), 2);
        Assertions.assertEquals(Integer.class, calenderDiff.getClass());
    }

    @Test
    void getCalendarDiffNullTest() {
        Assertions.assertThrows(NullPointerException.class, () -> DateUtil.getCalendarDiff(null, null, 0));
    }

    @Test
    void getCalendarDiffWithTwoDates() {
        Integer calenderDiff = DateUtil.getCalendarDiff(new Date(), new Date());
        Assertions.assertEquals(Integer.class, calenderDiff.getClass());
    }

    @Test
    void yearsSincePastTest() {
        Integer response = DateUtil.yearsSincePast(new Date());
        Assertions.assertEquals(Constants.ZERO, response);

        //given
        Date date = null;

        //then
        response = DateUtil.yearsSincePast(date);
        Assertions.assertEquals(Constants.ZERO, response);
    }

    @Test
    void yearsSincePastNullTest() {
        Integer response = DateUtil.yearsSincePast("12/12/2002");
        Assertions.assertEquals(21, response);
    }

    @Test
    void yearsSincePastBlankTest() {
        Integer response = DateUtil.yearsSincePast("");
        Assertions.assertEquals(0, response);
    }

    @Test
    void getEndOfDay() {
        Date response = DateUtil.getEndOfDay();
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
        Date response = DateUtil.getStartOfDay();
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
    void getTreatmentPlanFollowupDateForAssessmentDateNull() {
        Date dateResponse = DateUtil.getTreatmentPlanFollowupDateForAssessment("", 2, null);
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(Date.class, dateResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDateForAssessmentTest() {
        Date periodEmptyResponse = DateUtil.getTreatmentPlanFollowupDateForAssessment("", 2, new Date());
        Date periodDayResponse = DateUtil.getTreatmentPlanFollowupDateForAssessment("DAY", 2, new Date());
        Date periodWeekResponse = DateUtil.getTreatmentPlanFollowupDateForAssessment("WEEK", 2, new Date());
        Assertions.assertNotNull(periodEmptyResponse);
        Assertions.assertEquals(Date.class, periodEmptyResponse.getClass());
        Assertions.assertNotNull(periodDayResponse);
        Assertions.assertEquals(Date.class, periodDayResponse.getClass());
        Assertions.assertNotNull(periodWeekResponse);
        Assertions.assertEquals(Date.class, periodWeekResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDateForAssessmentPeriodDay() {
        Date dateResponse = DateUtil.getTreatmentPlanFollowupDateForAssessment("DAY", 2, new Date());
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(Date.class, dateResponse.getClass());
    }

    @Test
    void getTreatmentPlanFollowupDateForAssessmentPeriodWeek() {
        Date dateResponse = DateUtil.getTreatmentPlanFollowupDateForAssessment("WEEK", 2, new Date());
        Assertions.assertNotNull(dateResponse);
        Assertions.assertEquals(Date.class, dateResponse.getClass());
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

    @Test
    void addMinutesToCurrentDate() {
        Date response = DateUtil.addMinutesToCurrentDate(1);
        Assertions.assertNotNull(response);
    }

    @Test
    void addDaysToCurrentDate() {
        Date response = DateUtil.addDaysToCurrentDate(1);
        Assertions.assertNotNull(response);
    }

    @Test
    void getDiffInHoursWithNullValues() {
        Long response = DateUtil.getDiffInHours(null, new Date());
        Assertions.assertEquals(0, response);

        response = DateUtil.getDiffInHours(new Date(), null);
        Assertions.assertEquals(0, response);
    }

    @Test
    void getDateFieldWithValues() {
        Integer response = DateUtil.getDateField("12-12-2020", Constants.JSON_DATE_FORMAT, 2);
        Assertions.assertNull(response);
    }

    @Test
    void getDateFieldWithTwoValues() {
        Integer response = DateUtil.getDateField("12-12-2020", 2);
        Assertions.assertNull(response);
    }

    @Test
    void gettest() {
        System.out.println(DateUtil.getISOString(Calendar.getInstance()));
    }
}
