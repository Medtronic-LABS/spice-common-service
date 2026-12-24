package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serializable;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import lombok.Data;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.springframework.security.core.GrantedAuthority;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;

@Data
@Entity
@Table(name = TableConstants.TABLE_ROLE)
public class Role extends BaseEntity implements Serializable, GrantedAuthority {

    @Column(name =  FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.LEVEL)
    private Long level;

	@Column(name = FieldConstants.SUITE_ACCESS_NAME)
	private String suiteAccessName;

	/**
	 * UHIS-3593: replaces hardcoded AREA_MANAGER/DIVISIONAL_MANAGER/HO role-name checks in geo-scope
	 * resolution. One of {@code NONE}, {@code DIVISION}, {@code DISTRICT}, {@code CHIEFDOM} - how
	 * broad an area this role's assignments (user_division/user_district/user_chiefdom) cover.
	 * Defaults to {@code "NONE"} (matching the column's own DB default) so a plain {@code new
	 * Role()} built in Java - not going through the migration's SQL default - never inserts an
	 * explicit NULL into this NOT NULL column.
	 */
	@Column(name = FieldConstants.GEO_SCOPE_LEVEL)
	private String geoScopeLevel = "NONE";

	@Column(name = FieldConstants.DISPLAY_NAME)
	private String displayName;

	@Column(name = FieldConstants.ROLE_GROUP_NAME)
	private String groupName;

	@Column(name = FieldConstants.IS_CHIEFDOM_SCOPED)
	private boolean chiefdomScoped;

	@Column(name = FieldConstants.IS_NON_COMMUNITY)
	private boolean nonCommunity;

	@Column(name = FieldConstants.IS_TELECOUNSELOR)
	private boolean telecounselor;

	/** UHIS-3838: the role sees the Tele Support KPIs on the dashboard. */
	@Column(name = FieldConstants.IS_TELE_SUPPORT)
	private boolean teleSupport;

	@Column(name = FieldConstants.IS_HIERARCHY_VISIBILITY_SCOPED)
	private boolean hierarchyVisibilityScoped;

	@OneToMany(fetch = FetchType.LAZY)
    @Fetch(FetchMode.SELECT)
    @JoinColumn(name = FieldConstants.ROLE_ID)
	private List<CountryRole> countryRoles;

	@Column(name = FieldConstants.APP_TYPES, columnDefinition = "text[]")
	private List<String> appTypes;

	@ElementCollection
	@CollectionTable(name = TableConstants.TABLE_REPORT_PRIVILEGES,
			joinColumns = @JoinColumn(name = FieldConstants.ROLE_ID))
	@Column(name = FieldConstants.REPORT_PRIVILEGES)
	private Set<String> reportPrivileges = new HashSet<>();

    /** 
	 * @return the name property (getAuthority required by Acegi's GrantedAuthority
	 *         interface)
	 * @see org.springframework.security.core.GrantedAuthority#getAuthority()
	 */
	@Transient
	private String authority;

	public String getAuthority() {
		return getName();
	}

	@Override
	public boolean equals(Object object) {
		if (this == object)
			return true;
		if (!(object instanceof Role))
			return false;
		Role role = (Role) object;
		return !Objects.isNull(this.getId()) && this.getId() == role.getId();
	}

	public Role(Long id, String name) {
		super(id);
		this.name = name;
	}

	public Role() {}

	public Role(Long id, String name, Long level) {
		super(id);
		this.name = name;
		this.level = level;
	}

	public Role(Long id, String name, Long level, String suiteAccessName, List<String> appTypes) {
		super(id);
		this.name = name;
		this.level = level;
		this.suiteAccessName = suiteAccessName;
		this.appTypes = appTypes;
	}


	@Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + Objects.hash(authority, level, name);
        return result;
    }

	public String getDisplayName() {
		// Guard against LazyInitializationException when Role is loaded via User.roles
		// without an explicit fetch of countryRoles (OSIV may still initialize in-request).
		if (!Objects.isNull(UserContextHolder.getUserDto())
				&& Objects.nonNull(UserContextHolder.getUserDto().getCountry())
				&& Hibernate.isInitialized(this.countryRoles)
				&& !Objects.isNull(this.countryRoles)
				&& !this.countryRoles.isEmpty()) {
			return this.countryRoles.stream().filter(countryRole -> countryRole.getCountryId().equals(UserContextHolder.getUserDto().getCountry().getId())).findFirst().get().getDisplayName();
		}
		return this.displayName;
	}  
}
