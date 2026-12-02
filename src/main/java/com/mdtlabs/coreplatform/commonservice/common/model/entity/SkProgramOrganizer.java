package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.util.Date;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * <p>
 * Mapping between a Program Organizer (PO) user and the Shasthya Kormi (SK) users reporting to
 * them, backed by {@code public.sk_po}.
 * </p>
 *
 * <p>
 * Rows are effective-dated rather than deleted: untagging an SK closes the row
 * ({@link #effectiveTo} set) instead of removing it, so the assignment history is preserved. The
 * same convention is used by {@link SsSubVillage}.
 * </p>
 *
 * <p>
 * {@link #skId} is nullable. A row with a {@code null} {@code skId} is a <em>marker</em> row: it
 * records that the PO exists and currently has no SKs, which is what keeps SK-less POs visible in
 * the {@code ncd.sk_po_mapping} report. {@link #poId} is always set.
 * </p>
 *
 * <p>
 * Two partial unique indexes enforce the business rules at database level rather than through JPA,
 * so closed historical rows never conflict with the currently-open one
 * ({@code V2026_11_18_000__ALTER_SK_PO_FOR_PO_CENTRIC_MAPPING.sql}):
 * </p>
 * <ul>
 *   <li>{@code uk_sk_po_unique_open_sk} on {@code (sk_id) WHERE sk_id IS NOT NULL AND effective_to
 *       IS NULL} &mdash; an SK has at most one open mapping, across all POs.</li>
 *   <li>{@code uk_sk_po_unique_open_marker} on {@code (po_id) WHERE sk_id IS NULL AND effective_to
 *       IS NULL} &mdash; a PO has at most one open marker row.</li>
 * </ul>
 *
 * <p>
 * The surrogate {@code id} inherited from {@link BaseEntity} replaced an {@code @IdClass} over
 * {@code (skId, poId)}. That composite identity could not survive this change for three
 * independent reasons: it is the table's replica identity under the lakehouse publication; a
 * composite id with a {@code null} component is not valid in JPA, so marker rows could not be
 * persisted; and with soft delete {@code (sk_id, po_id)} is no longer unique over time.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = TableConstants.TABLE_SK_PO)
@NoArgsConstructor
public class SkProgramOrganizer extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * The Shasthya Kormi user, or {@code null} on a marker row (see the class javadoc).
     */
    @Column(name = FieldConstants.SK_ID)
    private Long skId;

    @Column(name = FieldConstants.PO_ID, nullable = false)
    private Long poId;

    /**
     * <p>
     * Defaults to "now" so a caller that constructs {@code new SkProgramOrganizer()} without
     * setting this explicitly does not hit a constraint violation - the column is {@code NOT NULL}
     * and Hibernate inserts every mapped column, so the database-side default alone would not
     * help. Mirrors {@link SsSubVillage#getEffectiveFrom()} for the same reason.
     * </p>
     */
    @Column(name = FieldConstants.EFFECTIVE_FROM, nullable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date effectiveFrom = new Date();

    /**
     * {@code null} while the mapping is current. Set when the row is closed, whether by untagging,
     * deactivation or deletion. This - not {@code isActive}/{@code isDeleted} - is the single
     * definition of "currently mapped" used by the API, the UI and the reporting ETL.
     */
    @Column(name = FieldConstants.EFFECTIVE_TO)
    @Temporal(TemporalType.TIMESTAMP)
    private Date effectiveTo;

    @Column(name = FieldConstants.DELETED_AT)
    @Temporal(TemporalType.TIMESTAMP)
    private Date deletedAt;

    /**
     * Opens a mapping row. {@code skId} may be {@code null} to open a marker row for a PO that has
     * no SKs.
     *
     * @param skId The Shasthya Kormi user ID, or {@code null} for a marker row.
     * @param poId The Program Organizer user ID.
     */
    public SkProgramOrganizer(Long skId, Long poId) {
        this.skId = skId;
        this.poId = poId;
    }
}
