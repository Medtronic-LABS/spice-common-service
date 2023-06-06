package com.mdtlabs.coreplatform.common.model.entity.spice;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

import lombok.Data;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;

/**
 * <p>
 * Message class represents a message entity with name, category, and type attributes.
 * </p>
 *
 * @author Divya S created on May 30, 2023
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_MESSAGE)
public class Message extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.CATEGORY)
    private String category;

    @Column(name = FieldConstants.TYPE)
    private String type;
}
