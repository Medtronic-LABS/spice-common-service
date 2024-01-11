package com.mdtlabs.coreplatform.commonservice.common.model.entity;

import java.io.Serializable;
import java.util.Objects;

import org.springframework.security.core.GrantedAuthority;

import com.mdtlabs.coreplatform.commonservice.common.FieldConstants;
import com.mdtlabs.coreplatform.commonservice.common.TableConstants;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = TableConstants.TABLE_ROLE)
public class Role extends BaseEntity implements Serializable, GrantedAuthority {

    @Column(name =  FieldConstants.NAME)
    private String name;

    @Column(name = FieldConstants.LEVEL)
    private String level;

	@Column(name = FieldConstants.SUITE_ACCESS_NAME)
	private String suiteAccessName;

	@Column(name = FieldConstants.DISPLAY_NAME)
	private String displayName;

	@Column(name = FieldConstants.ROLE_GROUP_NAME)
	private String groupName;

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

	public Role(Long id, String name, String level) {
		super(id);
		this.name = name;
		this.level = level;
	}

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = super.hashCode();
        result = prime * result + Objects.hash(authority, level, name);
        return result;
    }

    
}
