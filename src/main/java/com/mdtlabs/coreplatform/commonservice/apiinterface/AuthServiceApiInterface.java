package com.mdtlabs.coreplatform.commonservice.apiinterface;

import feign.FeignException;
import feign.Headers;

import java.util.Map;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;

/**
 * <p>
 * This an interface class in which you can implemented this class in any
 * class.
 * </p>
 *
 * @author Maria Antony Praveen created on Mar 04, 2024
 */
@FeignClient(name = "auth-service", url = "${auth-service}")
public interface AuthServiceApiInterface {

    @PostMapping("/authenticate")
    ContextsDTO validateToken(@RequestHeader("Authorization") String token, @RequestHeader("client") String client,
            @RequestHeader(value = "auth-cookie", required = false) String cookie) throws FeignException;

    @PostMapping("/session")
    @Headers("Content-Type: application/x-www-form-urlencoded")
    ResponseEntity<String> login(@RequestBody MultiValueMap formData, @RequestHeader String client);

    @PostMapping("/remove-token/{username}/{userId}")
    void deleteUserToken(@RequestHeader("Authorization") String token, @RequestHeader(value = "auth-cookie", required = false) String cookie, @RequestHeader("client") String client, @PathVariable("username") String username, @PathVariable("userId") Long userId) throws FeignException;

    @PostMapping("/users-remove-token")
    void deleteUsersToken(@RequestHeader("Authorization") String token, @RequestHeader(value = "auth-cookie", required = false) String cookie, @RequestHeader("client") String client, @RequestBody Map<Long, String> usernameIdMap) throws FeignException;
}
