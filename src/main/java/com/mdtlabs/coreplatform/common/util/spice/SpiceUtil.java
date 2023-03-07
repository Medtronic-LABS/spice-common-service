package com.mdtlabs.coreplatform.common.util.spice;

import java.util.Objects;

import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.util.ConversionUtil;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * This is used to set the bp log details.
 *
 * @author Prabu Created on 07 Feb 2023
 */
@NoArgsConstructor(access= AccessLevel.PRIVATE)
public class SpiceUtil {
    
    /**
     * Converts bp log values with respect to the unit given.
     *
     * @param bpLog - entity
     * @param unit - unit
     * @return BpLog - entity
     */
    public static BpLog convertBpLogUnits(BpLog bpLog, String unit) {
        Logger.logInfo("In BpLogServiceImpl, convert bp log units");
        if (!Objects.isNull(bpLog.getHeight())) {
            bpLog.setHeight(ConversionUtil.convertHeight(bpLog.getHeight(), unit));
        }
        if (!Objects.isNull(bpLog.getWeight())) {
            bpLog.setWeight(ConversionUtil.convertWeight(bpLog.getWeight(), unit));
        }
        if (!Objects.isNull(bpLog.getTemperature())) {
            bpLog.setTemperature(ConversionUtil.convertTemperature(bpLog.getTemperature(), unit));
        }
        return bpLog;
    }

}
