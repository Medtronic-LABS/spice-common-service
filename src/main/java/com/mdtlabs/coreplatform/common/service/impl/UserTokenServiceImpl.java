package com.mdtlabs.coreplatform.common.service.impl;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.entity.ApiRolePermission;
import com.mdtlabs.coreplatform.common.repository.CommonRepository;
import com.mdtlabs.coreplatform.common.service.UserTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import com.mdtlabs.coreplatform.common.model.entity.UserToken;
import com.mdtlabs.coreplatform.common.repository.UserTokenRepository;

/**
 * 
 * This an Service class for UserToken
 * 
 * @author Jeyaharini T A
 */
@Service("commonUserTokenService")
public class UserTokenServiceImpl implements UserTokenService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private CommonRepository commonRepository;
    
    @Autowired
    private UserTokenRepository userTokenRepository;

    /**
     * {@inheritDoc}
     */
    public void saveUserToken(String authToken, String username, String client, long userId) {
        try {
            String key = new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                    .append(Constants.COLON).append(username).append(Constants.COLON).append(authToken).toString();
            redisTemplate.opsForList().leftPush(key, authToken);
            redisTemplate.expire(key, Constants.AUTH_TOKEN_EXPIRY_MINUTES, TimeUnit.MINUTES);
            UserToken usertoken = new UserToken();
            usertoken.setAuthToken(authToken);
            usertoken.setClient(client);
            usertoken.setUserId(userId);
            userTokenRepository.save(usertoken);
        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteUserTokenByToken(String redisKey, String token) {
        try {
            redisTemplate.delete(redisKey);
            UserToken userToken = userTokenRepository.findByAuthToken(token);
            userToken.setActive(Constants.BOOLEAN_FALSE);
            userTokenRepository.save(userToken);
        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Cacheable("apiRolePermissions")
    public List<ApiRolePermission> getApiRolePermissions() {
        return commonRepository.getApiRolePermission();
    }
    
    /**
     * {@inheritDoc}
     */
    public void deleteUserTokenByUserName(String username, Long userId) {
        try {
            List<UserToken> userTokens = userTokenRepository.findByUserIdAndIsActiveTrue(userId);
            List<String> tokens =  userTokens.stream().map(authToken -> new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                    .append(Constants.COLON).append(username).append(Constants.COLON)
                    .append(authToken.getAuthToken()).toString()).toList();
            redisTemplate.delete(tokens);
            userTokens.stream().forEach(token -> token.setActive(Constants.BOOLEAN_FALSE));
            userTokenRepository.saveAll(userTokens);
        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
    }
    
}
