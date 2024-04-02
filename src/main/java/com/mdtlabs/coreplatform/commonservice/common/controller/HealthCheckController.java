package com.mdtlabs.coreplatform.commonservice.common.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.commonservice.common.message.SuccessCode;
import com.mdtlabs.coreplatform.commonservice.common.message.SuccessResponse;


/**
 * <p>
 *  Health Check controller designed to provide information on the
 *  health and status of a server or application
 * </p>
 *
 * @author Sharveshkumar created on 02 Apr 2024
 * 
 */
@RestController
@RequestMapping(value = "/health-check")
public class HealthCheckController {
 
    @GetMapping
	public SuccessResponse<Boolean> healthCheck() {
		return new SuccessResponse(SuccessCode.HEALTH_CHECK, 
				Boolean.TRUE, HttpStatus.OK);
	}
}   
