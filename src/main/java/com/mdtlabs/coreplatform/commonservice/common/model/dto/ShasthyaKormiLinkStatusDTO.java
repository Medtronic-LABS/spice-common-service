package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * A Shasthya Kormi (SK) offered by the Program Organizer (PO) form's picker, with its current
 * linking status. The picker shows every SK in the selected unions - linked and unlinked alike -
 * and the client decides what to disable, so an SK already on <em>this</em> PO's team stays
 * selectable while one belonging to another PO does not.
 * </p>
 *
 * <p>
 * These five fields are the whole contract. No villages, no username, no PO name: the client needs
 * only enough to label the row and to compare {@code linkedPoId} against the PO being edited.
 * </p>
 */
@Data
@NoArgsConstructor
public class ShasthyaKormiLinkStatusDTO {

    private Long id;

    private String firstName;

    private String lastName;

    /**
     * <p>
     * Whether this SK currently holds an <em>open</em> {@code sk_po} mapping. Closed rows are
     * history and do not count; a marker row has no {@code sk_id} and never participates.
     * </p>
     *
     * <p>
     * {@code @JsonProperty} is load-bearing. The field is named {@code linked}, not {@code isLinked},
     * so that Lombok's generated {@code isLinked()} getter and the field resolve to the same
     * logical Jackson property; naming the field {@code isLinked} made Jackson see the field
     * (renamed via {@code @JsonProperty}) and the getter (implicit name {@code linked}) as two
     * distinct properties, emitting both {@code "isLinked"} and {@code "linked"} on the wire.
     * </p>
     */
    @JsonProperty("isLinked")
    private boolean linked;

    /**
     * <p>
     * The PO this SK is mapped to, or {@code null} when unlinked. For identity comparison only -
     * the client checks it against the PO being edited. No name is returned because no screen
     * displays one.
     * </p>
     *
     * <p>
     * Note the absence of {@code @JsonInclude(NON_NULL)} on this class: it would drop this field
     * entirely for unlinked SKs rather than sending it as {@code null}.
     * </p>
     */
    private Long linkedPoId;

    public ShasthyaKormiLinkStatusDTO(Long id, String firstName, String lastName, Long linkedPoId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.linkedPoId = linkedPoId;
        this.linked = linkedPoId != null;
    }
}
