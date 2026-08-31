package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serializable;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * Direct mapping between a Shasthya Kormi (SK) user and the Program Organizer (PO) user
 * assigned to them. Backed by the bare {@code sk_po(sk_id, po_id)} table created in
 * {@code V2026_07_06_001__CREATE_SK_PO_TABLE.sql} (no surrogate id or audit columns yet;
 * those are expected to be added in a later migration).
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@IdClass(SkProgramOrganizer.SkProgramOrganizerId.class)
@Table(name = TableConstants.TABLE_SK_PO)
public class SkProgramOrganizer {

    @Id
    @Column(name = FieldConstants.SK_ID)
    private Long skId;

    @Id
    @Column(name = FieldConstants.PO_ID)
    private Long poId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkProgramOrganizerId implements Serializable {
        private Long skId;
        private Long poId;
    }
}
