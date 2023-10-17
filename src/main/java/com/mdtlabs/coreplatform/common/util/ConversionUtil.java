package com.mdtlabs.coreplatform.common.util;

import com.mdtlabs.coreplatform.common.UnitConstants;
import com.mdtlabs.coreplatform.common.model.dto.spice.PregnancyDetailsDTO;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Calendar;
import java.util.Date;
import java.util.Objects;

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
    public static Double convertHeight(Double value, String convertUnit) {
        Double height = null;
        if (!Objects.isNull(value)) {
            if (convertUnit.equals(UnitConstants.IMPERIAL)) {
                height = (value * UnitConstants.DEFAULT_HEIGHT_UNIT_VALUE);
            } else {
                height = (value / UnitConstants.DEFAULT_HEIGHT_UNIT_VALUE);
            }
            height = Double.parseDouble(String.format("%.2f", height));
        }
        return height;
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
    public static Double convertTemperature(Double value, String convertUnit) {
        Double temperature = null;
        if (!Objects.isNull(value)) {
            if (convertUnit.equals(UnitConstants.IMPERIAL)) {
                temperature = (((value - 32) * 5) / 9);
            } else {
                temperature = ((value * 9) / 5 + 32);
            }
            temperature = Double.parseDouble(String.format("%.2f", temperature));
        }
        return temperature;
    }

    /**
     * Convert Imperial unit weight(pounds) to Metric unit weight(kg) and vice versa
     *
     * @param value Weight value
     * @param convertUnit  Weight unit name
     * @returns value metric weight or imperial weight
     * @author Shrikanth
     */
    public static Double convertWeight(Double value, String convertUnit) {
        Double weight = null;
        if (!Objects.isNull(value)) {
            if (convertUnit.equals(UnitConstants.IMPERIAL)) {
                weight = (value / UnitConstants.DEFAULT_WEIGHT_UNIT_VALUE);
            } else {
                weight = (value * UnitConstants.DEFAULT_WEIGHT_UNIT_VALUE);
            }
            weight = Double.parseDouble(String.format("%.2f", weight));
        }
        return weight;
    }

    public static double convertMgDlToMmol(double value) {
        return Double.parseDouble(String.format("%.2f", (value / 18)));
    }

    /**
     * Convert temperature unit from imperial to metric and vise versa.
     *
     * @param requestData Request data containing pregnancy details
     * @param unit        Unit to convert
     * @return converted temperature
     * @author Niraimathi S
     */
    public static Double convertTemperatureUnitForPregnancy(PregnancyDetailsDTO requestData, String unit) {
        Double temperature = requestData.getTemperature();
        if (!Objects.isNull(temperature) && requestData.getUnitMeasurement().equals(UnitConstants.IMPERIAL)) {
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

    /**
     * Converts Mmol to Mgdl
     * 
     * @param value
     * @return
     */
    public static Double convertMmolToMgDl(Double value) {
        return Double.parseDouble(String.format("%.2f", (value * 18)));
    }
}
