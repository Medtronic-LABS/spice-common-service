package com.mdtlabs.coreplatform.common.service.Impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.ApiRolePermission;
import com.mdtlabs.coreplatform.common.model.entity.UserToken;
import com.mdtlabs.coreplatform.common.repository.CommonRepository;
import com.mdtlabs.coreplatform.common.repository.UserTokenRepository;
import com.mdtlabs.coreplatform.common.service.UserTokenService;

/**
 * 
 * This an Service class for UserToken
 * 
 * @author Jeyaharini T A
 */
@Service("commonUserTokenService")
//@Slf4j
public class UserTokenServiceImpl implements UserTokenService {

	@Autowired
	private UserTokenRepository userTokenRepository;
	
	@Autowired
	private RedisTemplate<String, UserToken> redisTemplate;

	@Autowired
	private CommonRepository commonRepository;

	/**
	 * {@inheritDoc}
	 */
    public UserToken saveUserToken(UserToken userToken, String username) {
        String key = new StringBuilder().append(username).append(Constants.DOUBLE_COLON)
                .append(userToken.getAuthToken()).toString();
        redisTemplate.opsForList().leftPush(key, userToken); 
        return userTokenRepository.save(userToken);
    }

	/**
     * {@inheritDoc}
     */
    public UserToken getUserTokenFromRedis(String jwtToken) {
        return userTokenRepository.findByAuthToken(jwtToken);
    }

	/**
	 * {@inheritDoc}
	 */
	public Optional<List<UserToken>> getUserTokenByUserID(Long userId) {

		Optional<List<UserToken>> getAllByUserId = userTokenRepository.findAllByUserId(userId);
		return getAllByUserId;
	}

	/**
	 * {@inheritDoc}
	 */
	public UserToken validateRefreshToken(long userId, String refreshToken) {
		return userTokenRepository.findByUserIdAndRefreshToken(userId, refreshToken);
	}

	/**
	 * {@inheritDoc}
	 */
	public int deleteUserTokenByToken(String redisKey, String authToken, Long userId) {
	    redisTemplate.delete(redisKey);
		int deleted = userTokenRepository.deleteByAuthToken(authToken, userId);
		return deleted;
	}

	/**
	 * {@inheritDoc}
	 */
	public int deleteUserTokenByUserID(Long userId) {

		int deleted = userTokenRepository.deleteByUserId(userId);
		return deleted;
	}

	/**
	 * {@inheritDoc}
	 */
	public int deleteUserTokenByToken(List<String> authTokenList, Long userId) {

		int deleted = userTokenRepository.deleteByAuthTokens(authTokenList, userId);
		return deleted;
	}

	/**
	 * {@inheritDoc}
	 */
	@Cacheable("apiRolePermissions")
	public List<ApiRolePermission> getApiRolePermissions() {
		return commonRepository.getApiRolePermission();
	}
}