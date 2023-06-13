package com.mdtlabs.coreplatform.common.model.entity.cfr;

import java.io.Serial;
import java.io.Serializable;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;
import org.hibernate.annotations.Type;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;

/**
 * <p>
 * Emr user site organization entity class used to store user and organization details of CFR role user.
 * </p>
 *
 * @author Vishwaeaswaran M
 */
@Entity
@Table(name = TableConstants.TABLE_EMR_USER_SITE_ORGANIZATION)
@Data
public class EmrUserSiteOrganization implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = FieldConstants.ID, nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = FieldConstants.USER_ID)
    private Long userId;

    @Column(name = FieldConstants.ORGANIZATION_ID, columnDefinition = "bigint[]")
    @Type(type = "list-array")
    private Set<Long> organizationId;
}
