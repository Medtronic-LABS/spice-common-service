package com.mdtlabs.coreplatform.common.model.entity.spice;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.TableConstants;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.vladmihalcea.hibernate.type.array.ListArrayType;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import lombok.Data;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;
import org.hibernate.annotations.TypeDefs;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;

import java.util.List;
import java.util.Map;

/**
 * This class is an Entity for SideMenu  which is used to get menu option available for particular user roles.
 * 
 * @author Niraimathi S
 */
@Data
@Table(name = TableConstants.TABLE_SIDE_MENU)
@Entity
@TypeDefs({ 
  @TypeDef(name = "jsonb", typeClass = JsonBinaryType.class),
  @TypeDef(name = Constants.LIST_ARRAY, typeClass = ListArrayType.class)
})
public class SideMenu extends BaseEntity {
	
	private static final long serialVersionUID = 1L;
	
	@Column(name = FieldConstants.ROLE_NAME)
	private String roleName;
	
	@Column(name = FieldConstants.MENU, columnDefinition = "jsonb")
	@Type(type = "jsonb")
	private Map<String, String> menus;

    @Column(name = FieldConstants.META, columnDefinition = Constants.COLUMN_DEFINITION_VARCHAR)
    @Type(type = Constants.LIST_ARRAY)
	private List<String> meta;
	
	@Transient
	private transient Object cultureValues;
	
	@Column(name = FieldConstants.DISPLAY_ORDER, columnDefinition = "jsonb")
	@Type(type = "jsonb")
	private Map<String, Integer> displayOrder;
}
