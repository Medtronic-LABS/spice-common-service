package com.mdtlabs.coreplatform.common.util;

import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyDetailsDTO;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Calendar;
import java.util.Date;

@NoArgsConstructor(access= AccessLevel.PRIVATE)
public class ConversionUtil {

    /**
     * Convert Imperial unit height(in) to Metric unit height(cm) and vice versa
     *
     * @param value Imperial height value
     * @param convertUnit  Height unit name
     * @returns value metric height or value imperial height
     * 
     */
    public static double convertHeight(double value, String convertUnit) {
        Double height;
        if (convertUnit.equals(UnitConstants.IMPERIAL)) {
            height = (value * UnitConstants.DEFAULT_HEIGHT_UNIT_VALUE);
        } else {
            height = (value / UnitConstants.DEFAULT_HEIGHT_UNIT_VALUE);
        }
        return Double.parseDouble(String.format("%.2d", height));
    }

    /**
     * Convert Imperial unit temperature(F) to Metric unit temperature(C) and vice
     * versa
     *
     * @param value Imperial temperature value
     * @param convertUnit  Temperature unit name
     * @returns value metric temperature or imperiar temperature
     * 
     */
    public static float convertTemperature(float value, String convertUnit) {
        float temperature;
        if (convertUnit.equals(UnitConstants.IMPERIAL)) {
            temperature = (((value - 32) * 5) / 9);
        } else {
            temperature = ((value * 9) / 5 + 32);
        }
        return Float.parseFloat(String.format("%.2f", temperature));
    }

    /**
     * Convert Imperial unit weight(pounds) to Metric unit weight(kg) and vice versa
     *
     * @param value Weight value
     * @param convertUnit  Weight unit name
     * @returns value metric weight or imperial weight
     * @author Shrikanth
     */
    public static double convertWeight(double value, String convertUnit) {
        double weight;
        if (convertUnit.equals(UnitConstants.IMPERIAL)) {
            weight = (value / UnitConstants.DEFAULT_WEIGHT_UNIT_VALUE);
        } else {
            weight = (value * UnitConstants.DEFAULT_WEIGHT_UNIT_VALUE);
        }
        return Double.parseDouble(String.format("%.2d", weight));
    }

    public static double convertMgDlToMmol(double value) {
        return Double.parseDouble(String.format("%.2d", (value / 18)));
    }

    /**
     * Convert temperature unit from imperial to metric and vise versa.
     *
     * @param requestData Request data containing pregnancy details
     * @param unit        Unit to convert
     * @return converted temperature
     * @author Niraimathi S
     */
    public static float convertTemperatureUnitForPregnancy(PregnancyDetailsDTO requestData, String unit) {
        float temperature = requestData.getTemperature();
        if (requestData.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
            temperature = ConversionUtil.convertTemperature(requestData.getTemperature(), unit);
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
