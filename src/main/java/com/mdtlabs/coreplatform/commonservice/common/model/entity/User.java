package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.SQLJoinTableRestriction;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.mdtlabs.coreplatform.commonservice.common.CustomAuthorityDeserializer;
import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;


@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@DynamicUpdate
@Table(name = TableConstants.TABLE_USER)
public class User extends TenantBaseEntity implements Serializable, UserDetails {

    private static final long serialVersionUID = 1L;

    @Column(name = FieldConstants.FIRST_NAME)
    private String firstName;

    @Column(name = FieldConstants.MIDDLE_NAME)
    private String middleName;

    @Column(name = FieldConstants.LAST_NAME)
    private String lastName;

    @Column(name = FieldConstants.GENDER)
    private String gender;

    @Column(name = FieldConstants.PHONE_NUMBER)
    private String phoneNumber;

    @Column(name = FieldConstants.USERNAME)
    private String username;

    @Column(name = FieldConstants.EMAIL)
    private String email;

    @Column(name = FieldConstants.FHIR_ID)
    private String fhirId;

    /**
     * The decrypt/encrypt key comes from {@code current_setting('app.pwd_key')} - a Postgres
     * session-level setting supplied via pgjdbc's {@code data-source-properties.options} (a libpq
     * startup-packet option, not a SQL statement), sourced from the {@code PASSWORD_COLUMN_KEY}
     * env var - rather than a literal baked into this annotation. JPA annotation attributes must
     * be compile-time constants, so unlike a {@code @Value} field this SQL text itself can never
     * embed the actual key (UHIS-3487).
     * <p>
     * The setting is named {@code pwd_key}, not {@code password_key}: Hibernate's
     * {@code @ColumnTransformer} rewrites every textual occurrence of the physical column name
     * ({@code password}) in the read/write expression to its table-aliased form for joined
     * queries. A setting name containing the substring {@code password} gets mangled the same
     * way (e.g. {@code app.password_key} -> {@code app.u1_0.password_key}), which Postgres then
     * rejects as an unrecognized configuration parameter - this only surfaces on a real
     * Hibernate-managed entity load (e.g. login), never on raw JDBC.
     * </p>
     */
    @ColumnTransformer(forColumn = "", read = "public.pgp_sym_decrypt(password::bytea, current_setting('app.pwd_key'))",
        write = "public.pgp_sym_encrypt(?, current_setting('app.pwd_key'))")
    @Column(name = FieldConstants.PASSWORD, columnDefinition  = "bytea")
    @ToString.Exclude
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Column(name = "password_hash", columnDefinition = "text")
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private String passwordHash;

    @Column(name = FieldConstants.COUNTRY_CODE)
    private String countryCode;

    @Column(name = FieldConstants.IS_BLOCKED)
    private Boolean isBlocked = false;

    @Column(name = FieldConstants.BLOCKED_DATE, columnDefinition = "TIMESTAMP")
    @Temporal(TemporalType.TIMESTAMP)
    private Date blockedDate;

    @Column(name = FieldConstants.FORGET_PASSWORD_TOKEN)
    private String forgetPasswordToken;

    @Column(name = FieldConstants.FORGET_PASSWORD_SHORT_TOKEN)
    private String forgetPasswordShortToken;

    @Column(name = FieldConstants.FORGET_PASSWORD_TIME, columnDefinition = "TIMESTAMP")
    @Temporal(TemporalType.TIMESTAMP)
    private Date forgetPasswordTime;

    @Column(name = FieldConstants.FORGET_PASSWORD_COUNT)
    private int forgetPasswordCount = 0;

    @Column(name = FieldConstants.INVALID_LOGIN_TIME, columnDefinition = "TIMESTAMP")
    @Temporal(TemporalType.TIMESTAMP)
    private Date invalidLoginTime;

    @Column(name = FieldConstants.INVALID_LOGIN_ATTEMPTS)
    private int invalidLoginAttempts = 0;

    @Column(name = FieldConstants.IS_PASSWORD_RESET_ENABLED)
    private Boolean isPasswordResetEnabled = false;

    @Column(name = FieldConstants.PASSWORD_RESET_ATTEMPTS)
    private int passwordResetAttempts = 0;
    
    @Column(name = FieldConstants.LAST_LOGGED_IN)
    private Date lastLoggedIn;

    @ManyToOne
    @JoinColumn(name = FieldConstants.COUNTRY_ID)
    private Country country;

    @ManyToOne
    @JoinColumn(name = FieldConstants.TIMEZONE_ID)
    private Timezone timezone;

    @Column(name = FieldConstants.SUITE_ACCESS, columnDefinition = "varchar[]")
    private Set<String> suiteAccess = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SELECT)
    @JoinTable(name = TableConstants.TABLE_USER_ORGANIZATION, joinColumns = {
        @JoinColumn(name = FieldConstants.USER_ID) }, inverseJoinColumns = {
            @JoinColumn(name = FieldConstants.ORGANIZATION_ID) })
    private Set<Organization> organizations = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SELECT)
    @JoinTable(name = TableConstants.TABLE_USER_ROLE, joinColumns = {
        @JoinColumn(name = FieldConstants.USER_ID) }, inverseJoinColumns = {
            @JoinColumn(name = FieldConstants.ROLE_ID) })
    private Set<Role> roles = new HashSet<>();

    /**
     * <p>
     * A plain bag with no {@code @OrderColumn}: any change to this collection - including
     * re-setting it to the same village ids, e.g. {@code activateAdmin} - makes Hibernate delete
     * and re-insert the whole {@code user_village} join-table row set rather than diff it.
     * {@code user_village}'s {@code BEFORE DELETE} trigger closes each deleted row with an
     * {@code effective_to} timestamp before it goes, so history is preserved as closed rows - but
     * every re-inserted row (including villages that didn't actually change) gets a fresh
     * {@code effective_from = CURRENT_TIMESTAMP}, losing its original start date. This is a known
     * limitation (UHIS-2538): a full fix means mapping {@code user_village} as its own entity
     * (like {@link UserBranch}) so changes can be diffed and only the villages that actually
     * changed get a new row.
     * </p>
     */
    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SELECT)
    @SQLJoinTableRestriction("is_active = true AND is_deleted = false")
    @JoinTable(name = TableConstants.TABLE_USER_VILLAGE, joinColumns = {
        @JoinColumn(name = FieldConstants.USER_ID) }, inverseJoinColumns = {
            @JoinColumn(name = FieldConstants.VILLAGE_ID) })
    private List<Village> villages = new ArrayList<>();

    /**
     * <p>
     * Write-only, request-scoped, and never persisted (see {@code @Transient}): a way to pass an
     * explicitly-requested village effective-from date into {@code UserServiceImpl}'s create/
     * activate paths without changing their method signatures. Not populated when a {@link User}
     * is loaded from the database, not visible to any consumer other than whichever request set
     * it, and only honoured on user creation or {@code activateAdmin} - not on the general update
     * path. New code that needs this value should prefer passing it as an explicit method
     * argument instead of relying on it being set here.
     * </p>
     */
    @Transient
    private Date villageEffectiveFrom;

    @Column(name = FieldConstants.COMMUNITY_UNIT_ID)
    private Long communityUnitId;

    @ManyToOne
    @JoinColumn(name = FieldConstants.CULTURE_ID)
    private Culture culture;
    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SELECT)
    @JoinTable(name = TableConstants.TABLE_INSIGHT_USER_ORGANIZATION, joinColumns = {
            @JoinColumn(name = FieldConstants.USER_ID) }, inverseJoinColumns = {
            @JoinColumn(name = FieldConstants.ORGANIZATION_ID) })
    private List<Organization> insightUserOrganization = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SELECT)
    @JoinTable(name = TableConstants.TABLE_REPORT_USER_ORGANIZATION, joinColumns = {
            @JoinColumn(name = FieldConstants.USER_ID) }, inverseJoinColumns = {
            @JoinColumn(name = FieldConstants.ORGANIZATION_ID) })
    private List<Organization> reportUserOrganization = new ArrayList<>();

    @Column(name = FieldConstants.Insight_ID)
    private Integer insightId;

    @Column(name = FieldConstants.IS_TERMS_AND_CONDITION_ACCEPTED)
    private Boolean isTermsAndConditionsAccepted = false;
    
    @ManyToOne
    @JoinColumn(name = FieldConstants.DESIGNATION_ID)
    private Designation designation;

//    @Column(name = FieldConstants.USER_UNIT_ID)
//    private String userUnitId;

    @Override
    @Transient
    @JsonDeserialize(using = CustomAuthorityDeserializer.class)
    public Set<GrantedAuthority> getAuthorities() {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        authorities.addAll(roles);
        return authorities;
    }

    @Transient
    private String shortenUrl;

    @Override
    public boolean isAccountNonExpired() {
        return false;
    }

    @Override
    public boolean isAccountNonLocked() {
        return false;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return false;
    }

    @Override
    public boolean isEnabled() {
        return super.isActive();
    }

    public void setEnabled(boolean isActive) {
        super.setActive(isActive);
    }

    public User(Long id) {
        super(id);
    }

    /**
     * Default Constructor for User Entity.
     */
    public User() {

    }
}
