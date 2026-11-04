package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * <p>
 * One remote resync request for a user: a reset (token and scope), frozen while its data is being
 * corrected. Saving a new request deactivates the user's previous one, so the active row is the
 * user's current state and the inactive rows are its history. Deliberately not tenant-scoped: it
 * belongs to the user and is read by auth-service during login.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = TableConstants.TABLE_USER_RESYNC_REQUEST)
@NoArgsConstructor
public class UserResyncRequest extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.USER_ID, nullable = false)
    private Long userId;

    @Column(name = FieldConstants.RESYNC_TOKEN)
    private String resyncToken;

    @Column(name = FieldConstants.RESYNC_SCOPE)
    private String resyncScope;

    @Column(name = FieldConstants.IS_FROZEN, nullable = false)
    private boolean isFrozen;
}
