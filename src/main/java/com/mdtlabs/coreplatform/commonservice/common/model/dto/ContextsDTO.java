package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

@Data
public class ContextsDTO {
    
    private UserContextDTO userDetail;

    private Object tenants;

    /**
     * Short-lived, auth-service-signed assertion standing in for {@link #userDetail}, minted by
     * {@code AuthenticationValidation} on every successful validation. Forwarded downstream as
     * {@code Constants#HEADER_INTERNAL_ASSERTION} by each service's {@code FeignConfig}/
     * {@code RestTemplateConfig}, letting {@code AuthenticationFilter} take its fast verify-only
     * path instead of re-validating against auth-service on every hop.
     */
    private String internalAssertion;

    public ContextsDTO(UserContextDTO userDetail, Object tenants) {
        this.userDetail = userDetail;
        this.tenants = tenants;
    }


}
