package com.mdtlabs.coreplatform.common.service.Impl;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.model.entity.ApiRolePermission;
import com.mdtlabs.coreplatform.common.repository.CommonRepository;
import com.mdtlabs.coreplatform.common.service.UserTokenService;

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

    /**
     * {@inheritDoc}
     */
    public void saveUserToken(String authToken, String username) {
        String key = new StringBuilder().append(Constants.SPICE).append(Constants.COLON).append(Constants.LOGIN)
                .append(Constants.COLON).append(username).append(Constants.COLON).append(authToken).toString();
        redisTemplate.opsForList().leftPush(key, authToken);
        redisTemplate.expire(key, Constants.AUTH_TOKEN_EXPIRY_MINUTES, TimeUnit.MINUTES);
    }

    /**
     * {@inheritDoc}
     */
    public void deleteUserTokenByToken(String redisKey, String authToken, Long userId) {
        redisTemplate.delete(redisKey);
    }

    /**
     * {@inheritDoc}
     */
    @Cacheable("apiRolePermissions")
    public List<ApiRolePermission> getApiRolePermissions() {
        return commonRepository.getApiRolePermission();
    }
}
