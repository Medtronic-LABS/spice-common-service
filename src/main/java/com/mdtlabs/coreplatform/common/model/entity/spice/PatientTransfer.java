package com.mdtlabs.coreplatform.common.model.entity.spice;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.model.enumeration.spice.PatientTransferStatus;

import lombok.Data;

/**
 * <p>
 * This class is an Entity for patient transfer details which contains necessary fields.
 * </p>
 *
 * @author Jeyaharini T A created on Jun 30, 2022
 *
 */
@Data
@Entity
@Table(name = TableConstants.TABLE_PATIENT_TRANSFER)
public class PatientTransfer extends TenantBaseEntity {

  private static final long serialVersionUID = 1L;

  @JoinColumn(name = FieldConstants.TRANSFER_TO)
  @ManyToOne(fetch = FetchType.LAZY)
  private User transferTo;

  @JoinColumn(name = FieldConstants.TRANSFER_BY)
  @ManyToOne(fetch = FetchType.LAZY)
  private User transferBy;

  @JoinColumn(name = FieldConstants.TRANSFER_SITE)
  @ManyToOne(fetch = FetchType.LAZY)
  private Site transferSite;

  @JoinColumn(name = FieldConstants.OLD_SITE)
  @ManyToOne(fetch = FetchType.LAZY)
  private Site oldSite;

  @Column(name = FieldConstants.TRANSFER_REASON)
  private String transferReason;

  @Column(name = FieldConstants.TRANSFER_REJECT_REASON)
  private String rejectReason;

  @Column(name = FieldConstants.OLD_PROGRAM_ID)
  private Long oldProgramId;

  @JoinColumn(name = FieldConstants.PATIENT_TRACK_ID)
  @ManyToOne(fetch = FetchType.LAZY)
  private PatientTracker patientTracker;

  @Enumerated(EnumType.STRING)
  @Column(name = FieldConstants.TRANSFER_STATUS)
  private PatientTransferStatus transferStatus;

  @Column(name = FieldConstants.IS_SHOW)
  private boolean isShow = true;
}
