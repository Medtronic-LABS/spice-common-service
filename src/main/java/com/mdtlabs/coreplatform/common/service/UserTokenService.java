package com.mdtlabs.coreplatform.common.service;

import java.util.List;
import java.util.Optional;

import com.mdtlabs.coreplatform.common.model.entity.ApiRolePermission;

/**
 * This an interface class for UserToken entity
 *
 * @author Jeyaharini T A
 */
public interface UserTokenService {

	/**
	 * To save the UserToken
	 * 
	 * @param userToken
	 * @return UserToken
	 */
	public void saveUserToken(String authToken, String username);


	/**
	 * <p>
	 * This method used to delete all UserTokens by given authToken.
	 * </p>
	 *
	 * @param authToken
	 * @param userId    userId
	 * @return int
	 */
	void deleteUserTokenByToken(String redisKey, String authToken, Long userId); 

	/**
	 * This method used to get the api's with role which has permissions to access
	 * 
	 * @return
	 */
	List<ApiRolePermission> getApiRolePermissions();

}