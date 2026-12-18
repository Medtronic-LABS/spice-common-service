package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * The Country class represents a country entity with properties such as name, country code, unit
 * measurement, and region code.
 * </p>
 *
 * @author Karthick
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = TableConstants.TABLE_COUNTRY)
@NoArgsConstructor
public class Country extends TenantBaseEntity {

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.PHONE_NUMBER_CODE)
    private String phoneNumberCode;

    @Column(name = FieldConstants.UNIT_MEASUREMENT)
    private String unitMeasurement;

    @Column(name = FieldConstants.REGION_CODE)
    private String regionCode;

    @Column(name = FieldConstants.APP_TYPES, columnDefinition = "text[]")
    private List<String> appTypes;

    @Column(name = FieldConstants.DISPLAY_VALUES)
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> displayValues;

    public Country(String name) {
        this.name = name;
    }
}
