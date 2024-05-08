package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serial;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

/**
 * The persistent class for the Dosage frequency table in the database.
 *
 * @author Yogeshwaran on May 7, 2024
 */
@Data
@Entity
@Table(name = TableConstants.DOSAGE_FREQUENCY)
public class DosageFrequency extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@Id
	@Column(name = FieldConstants.ID)
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = FieldConstants.NAME)
	private String name;
	
	@Column(name = FieldConstants.DESCRIPTION)
	private String description;
	
	@Column(name = FieldConstants.DISPLAY_ORDER)
	private int displayOrder;

	@Column(name = FieldConstants.QUANTITY)
	private Long quantity;
}

