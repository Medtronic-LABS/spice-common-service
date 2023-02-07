package com.mdtlabs.coreplatform.common.util.spice;

import java.util.Objects;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mdtlabs.coreplatform.common.model.entity.spice.BpLog;
import com.mdtlabs.coreplatform.common.util.ConversionUtil;

/**
 * This is used to set the bp log details.
 *
 * @author Prabu Created on 07 Feb 2023
 */
public class SpiceUtil {
    
    public static Logger logger = LogManager.getLogger(SpiceUtil.class);
    
    /**
     * Converts bp log values with respect to the unit given.
     *
     * @param bpLog - entity
     * @param unit - unit
     * @return BpLog - entity
     */
    public static BpLog convertBpLogUnits(BpLog bpLog, String unit) {
        logger.info("In BpLogServiceImpl, convert bp log units");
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
