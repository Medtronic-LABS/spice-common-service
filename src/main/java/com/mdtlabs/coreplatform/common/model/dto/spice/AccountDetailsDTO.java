package com.mdtlabs.coreplatform.common.model.dto.spice;

import java.util.List;

import org.modelmapper.ModelMapper;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.model.entity.spice.AccountWorkflow;

import lombok.Data;

/**
 * This class is an Data transfer object for Account Entity.
 * 
 * @author Niraimathi S
 *
 */
@Data
public class AccountDetailsDTO {
    private Long id;

    private String name;

    private int maxNoOfUsers;

    private Long tenantId;

    private CountryDTO country;

    private List<AccountWorkflow> clinicalWorkflow;

    private List<AccountWorkflow> customizedWorkflow;

    private List<UserOrganizationDTO> users;

    private String countryCode;

    public List<AccountWorkflowDetailsDTO> getClinicalWorkflow() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(clinicalWorkflow, new TypeToken<List<AccountWorkflowDetailsDTO>>() {
        }.getType());
    }

    public List<AccountWorkflowDetailsDTO> getCustomizedWorkflow() {
        ModelMapper modelMapper = new ModelMapper();
        return modelMapper.map(customizedWorkflow, new TypeToken<List<AccountWorkflowDetailsDTO>>() {
        }.getType());
    }

}
