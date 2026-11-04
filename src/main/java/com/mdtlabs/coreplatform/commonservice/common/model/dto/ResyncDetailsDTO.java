package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import lombok.Data;

/**
 * <p>
 * The user's current remote resync request, returned on login and carried in the JWT USER_DATA
 * claim. A device deletes the scoped part of its synced data and downloads it again when the token
 * differs from the last one it applied; while frozen, the device stops at login and the fetch APIs
 * reject the user, so the data can be corrected first.
 * </p>
 */
@Data
public class ResyncDetailsDTO {

    private String token;

    private String scope;

    private boolean frozen;
}
