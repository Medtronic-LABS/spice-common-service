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
 * Division entity: level between Country and District (e.g. Bangladesh Divisions).
 * Hierarchy: Country → Division → District → Chiefdom → Village → Sub-Village.
 *
 * @see com.mdtlabs.coreplatform.commonservice.common.model.entity.District
 */
@Entity
@Table(name = TableConstants.TABLE_DIVISION)
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class Division extends TenantBaseEntity {

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CODE)
    private String code;

    @Column(name = FieldConstants.COUNTRY_ID)
    private Long countryId;

    public Division(String name) {
        this.name = name;
    }

    public Division(String name, String code, Long countryId, Long tenantId) {
        this.name = name;
        this.code = code;
        this.countryId = countryId;
        this.tenantId = tenantId;
    }

    public Division(String name, Long countryId, Long tenantId) {
        this.name = name;
        this.countryId = countryId;
        this.tenantId = tenantId;
    }
}
