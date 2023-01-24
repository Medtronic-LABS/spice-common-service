package com.mdtlabs.coreplatform.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.mdtlabs.coreplatform.common.model.entity.UserToken;

import redis.clients.jedis.JedisPoolConfig;


/**
 * <p>
 * Redis configuration on user token.
 * </p>
 *
 * @author Prabu Created on 04 Jan 2023
 *
 */
@Configuration
@EnableRedisRepositories
public class RedisConfig {

    @Value("${spring.redis.host}")
    private String redisHost;

    @Value("${spring.redis.port}")
    private int redisPort;
    
    @Value("${spring.redis.password}")
    private String redisPassword;

    @Bean
    public JedisConnectionFactory connectionFactory() {
        RedisStandaloneConfiguration redisStandaloneconfiguration = new RedisStandaloneConfiguration();
        redisStandaloneconfiguration.setHostName(redisHost);
        redisStandaloneconfiguration.setPort(redisPort);
        redisStandaloneconfiguration.setPassword(redisPassword);
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxIdle(Constants.ONE);
        poolConfig.setBlockWhenExhausted(Constants.BOOLEAN_TRUE);
        JedisClientConfiguration.JedisPoolingClientConfigurationBuilder jedisConfig = 
            (JedisClientConfiguration.JedisPoolingClientConfigurationBuilder) JedisClientConfiguration.builder();
        jedisConfig.poolConfig(poolConfig);
        JedisClientConfiguration jedisClientConfig = jedisConfig.build();
        return new JedisConnectionFactory(redisStandaloneconfiguration, jedisClientConfig);
    }
    
    
    @Bean
    public RedisTemplate<String, UserToken> template() {
        RedisTemplate<String, UserToken> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory());
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new JdkSerializationRedisSerializer());
        template.setValueSerializer(new JdkSerializationRedisSerializer());
        template.setEnableTransactionSupport(true);
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return builder -> builder.withCacheConfiguration(Constants.TOKENS,
                RedisCacheConfiguration.defaultCacheConfig());
    }

    @Bean
    public RedisCacheConfiguration cacheConfiguration() {
        return RedisCacheConfiguration.defaultCacheConfig().disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer()));
    }

}
