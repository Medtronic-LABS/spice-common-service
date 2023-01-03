package com.mdtlabs.coreplatform.common.util;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyRequestDTO;

public class ConvertionUtil {

    public static void convertUnit(Map<String, Float> data, String unit) {

        // for (String field : UnitConstants.FIELDS) {
        // if (unit == UnitConstants.IMPERIAL) {
        // float imperialValue = convertMetricToImperial(data[field], field);
        // data[field] = Number(imperialValue);
        // } else if (unit === UnitConstants.METRIC) {
        // const metricValue = AppUtils.convertImperialToMetric(data[field],
        // field);
        // data[field] = Number(metricValue);
        // }

        // }

    }

    /**
     * Convert Imperial unit height(in) to Metric unit height(cm) and vice versa
     *
     * @param value Imperial height value
     * @param unit  Height unit name
     * @returns value metric height or value imperial height
     * 
     */
    public static float convertHeight(float value, String convertUnit) {
        float height = 0.0f;
        if (convertUnit == UnitConstants.IMPERIAL) {
            height = (value * UnitConstants.DEFAULT_HEIGHT_UNIT_VALUE);
        } else {
            height = (value / UnitConstants.DEFAULT_HEIGHT_UNIT_VALUE);
        }
        return Float.parseFloat(String.format("%.2f", height));
    }

    /**
     * Convert Imperial unit temperature(F) to Metric unit temperature(C) and
     * vice versa
     *
     * @param value Imperial temperature value
     * @param unit  Temperature unit name
     * @returns value metric temperature or imperiar temperature
     * 
     */
    public static float convertTemperature(float value, String convertUnit) {
        float temperature = 0.0f;
        if (convertUnit == UnitConstants.IMPERIAL) {
            temperature = (((value - 32) * 5) / 9);
        } else {
            temperature = ((value * 9) / 5 + 32);
        }
        return Float.parseFloat(String.format("%.2f", temperature));
    }

    /**
     * Convert Imperial unit weight(pounds) to Metric unit weight(kg) and vice
     * versa
     *
     * @param value Weight value
     * @param unit  Weight unit name
     * @returns value metric weight or imperial weight
     * @author Shrikanth
     */
    public static float convertWeight(float value, String convertUnit) {
        float weight = 0.0f;
        if (convertUnit == UnitConstants.IMPERIAL) {
            weight = (value / UnitConstants.DEFAULT_WEIGHT_UNIT_VALUE);
        } else {
            weight = (value * UnitConstants.DEFAULT_WEIGHT_UNIT_VALUE);
        }
        return Float.parseFloat(String.format("%.2f", weight));
    }

    public static float convertMgDlToMmol(float value) {
        return Float.parseFloat(String.format("%.2f", (value / 18)));
    }

    /**
     * Convert temperature unit from imperial to metric and vise versa.
     *
     * @param requestData Request data containing pregnancy details
     * @param unit        Unit to convert
     * @return converted temperature
     * @author Niraimathi S
     */
    public static float convertTemperatureUnitForPregnancy(
            PregnancyRequestDTO requestData, String unit) {
        float temperature = requestData.getTemperature();
        if (requestData.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
            temperature = ConvertionUtil
                    .convertTemperature(requestData.getTemperature(), unit);
        }
        return temperature;
    }

    /**
     * Calculates patient Age.
     *
     * @param age  Patient's old age
     * @param date patient enrolled/created date
     * @return patient's new age.
     * @author Niraimathi S
     */
    public static int calculatePatientAge(int age, Date date) {
        return age + DateUtil.getCalendarDiff(date, new Date(), Calendar.YEAR);
    }
}
