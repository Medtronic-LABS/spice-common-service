package com.mdtlabs.coreplatform.common.service;

import com.mdtlabs.coreplatform.common.model.entity.ApiRolePermission;

import java.util.List;

/**
 * This an interface class for UserToken entity
 *
 * @author Jeyaharini T A
 */
public interface UserTokenService {

	/**
	 * To save the UserToken
	 * 
	 * @param authToken
	 */
	public void saveUserToken(String authToken, String username, String client, long userId);

	/**
	 * <p>
	 * This method used to delete all UserTokens by given authToken.
	 * </p>
	 *
	 * @param authToken
	 * @param userId
	 * @param redisKey
	 */
	void deleteUserTokenByToken(String redisKey, String token); 

	/**
	 * This method used to get the api's with role which has permissions to access
	 * 
	 * @return
	 */
	List<ApiRolePermission> getApiRolePermissions();

}