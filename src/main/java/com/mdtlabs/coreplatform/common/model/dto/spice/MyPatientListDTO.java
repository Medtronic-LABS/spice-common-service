package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;
import java.util.Objects;

import com.mdtlabs.coreplatform.common.util.ConversionUtil;

import lombok.Data;

/**
 * Fields needs to be listed in the My patients list.
 *
 * @author Jeyaharini T A created on Feb 07, 2023
 *
 */
@Data
public class MyPatientListDTO {
    private Long id;

	private String nationalId;
	
	private Long programId;

    private String firstName;

    private String lastName;

    private String gender;

    private int age;

    private boolean isInitialReview;

    private String patientStatus;

    private boolean isRedRiskPatient;

    private Date enrollmentAt;

    private Long patientId;

    private Long screeningLogId;
    
	private Date createdAt;
	
    public void setAge(int age) {
        this.age = age;
        if (!Objects.isNull(this.enrollmentAt)) {
            this.age = ConversionUtil.calculatePatientAge(this.age, this.enrollmentAt);
        } else if (!Objects.isNull(this.createdAt)) {
            this.age = ConversionUtil.calculatePatientAge(this.age, this.createdAt);
        }
    }


    
}
