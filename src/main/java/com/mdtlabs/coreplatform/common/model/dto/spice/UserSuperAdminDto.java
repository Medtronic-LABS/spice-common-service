package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.Date;

import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.common.model.dto.TimezoneDTO;
import com.mdtlabs.coreplatform.common.model.entity.Timezone;

import lombok.Data;

@Data
public class UserSuperAdminDto {

    private long id;

    private String firstName;

    private String lastName;

    private String gender;

    private long tenantId;

    private String email;

    private String phoneNumber;

    private Date createdAt;

    private Date updatedAt;

    private Timezone timezone;

    private String countryCode;

    private Long timezoneId;

    private String username;

    public TimezoneDTO getTimezone() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(timezone, TimezoneDTO.class);
    }

    public String getEmail() {
        return this.username;
    }

    public void setEmail(String email) {
        this.email = this.username;
    }

}
