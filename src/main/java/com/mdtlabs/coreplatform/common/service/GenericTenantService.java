package com.mdtlabs.coreplatform.common.service;

import com.mdtlabs.coreplatform.common.model.entity.TenantBaseEntity;

import java.util.List;

/**
 * <p>
 * This an interface class in which you can implemented this class in any
 * tenant based class.
 * </p>
 * 
 * @author Niraimathi S created on Dec 21, 2022
 */
public interface GenericTenantService<T extends TenantBaseEntity> {
	/**
	 * This method is used to get all entity values
	 * 
	 * @return List of entities
	 */
	List<T> findAll();

	/**
	 * This method is used to save the entity value
	 * 
	 * @param entity - value to be saved
	 * @return entity - saved entity
	 */
	T save(T entity);

	/**
	 * This method is used to fetch an entity
	 * 
	 * @param id - id of the entity to be fetched
	 * @return entity
	 */
	T findById(Long id);
	

}
