package com.mdtlabs.coreplatform.commonservice;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import org.apache.catalina.connector.ClientAbortException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.mdtlabs.coreplatform.commonservice.apiinterface.AuthServiceApiInterface;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.InternalAssertionContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.logger.MdcFilter;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.ApiRolePermission;
import com.mdtlabs.coreplatform.commonservice.common.repository.ApiRolePermissionRepository;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;

class AuthenticationFilterTest {

    private AuthServiceApiInterface authServiceApiInterface;
    private RedisTemplate<String, Map<String, Map<String, List<String>>>> redisApiPermissionTemplate;
    private RedisTemplate<String, Map<String, List<String>>> redisOpenUriTemplate;
    private ApiRolePermissionRepository apiRolePermissionRepository;
    private InternalAssertionService internalAssertionService;
    private AuthenticationFilter authenticationFilter;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        authServiceApiInterface = mock(AuthServiceApiInterface.class);
        redisApiPermissionTemplate = mock(RedisTemplate.class);
        redisOpenUriTemplate = mock(RedisTemplate.class);
        apiRolePermissionRepository = mock(ApiRolePermissionRepository.class);
        internalAssertionService = mock(InternalAssertionService.class);
        authenticationFilter = new AuthenticationFilter(authServiceApiInterface, redisApiPermissionTemplate,
                redisOpenUriTemplate, apiRolePermissionRepository, internalAssertionService);

        // Empty API-permission cache -> falls through to the DB, stubbed empty too; every request
        // that isn't otherwise a bypass will fail isValidRoleExist unless the user itself bypasses.
        HashOperations<String, String, Map<String, Map<String, List<String>>>> apiPermissionHashOps = mock(HashOperations.class);
        doReturn(apiPermissionHashOps).when(redisApiPermissionTemplate).opsForHash();
        when(apiPermissionHashOps.entries(Constants.API_PERMISSION_KEY)).thenReturn(new HashMap<>());
        when(apiRolePermissionRepository.findByServiceNameAndTypeAndIsActiveTrueAndIsDeletedFalse(anyString(), anyString()))
                .thenReturn(List.<ApiRolePermission>of());

        // Empty open-URI cache by default; individual tests override for the OPEN_URI-bypass case.
        HashOperations<String, String, Map<String, List<String>>> openUriHashOps = mock(HashOperations.class);
        doReturn(openUriHashOps).when(redisOpenUriTemplate).opsForHash();
        when(openUriHashOps.entries(Constants.OPEN_URI_KEY)).thenReturn(new HashMap<>());

        // Simulate a reused Tomcat thread carrying over stale context from a previous request -
        // the exact leak scenario the mandatory clear() fix guards against.
        InternalAssertionContextHolder.set("stale-assertion-from-a-previous-request");
        UserContextDTO staleUserFromPreviousRequest = new UserContextDTO();
        staleUserFromPreviousRequest.setUsername("stale.user.from.a.previous.request");
        UserContextHolder.setUserDto(staleUserFromPreviousRequest);
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        InternalAssertionContextHolder.clear();
        UserContextHolder.clear();
        MDC.clear();
    }

    /** Authenticates user 42 via the internal-assertion path and returns the MDC the downstream chain saw. */
    private Map<String, String> mdcSeenByChain(String tenantHeader) throws ServletException, IOException {
        return mdcSeenByChain(tenantHeader, 0L);
    }

    /** Same, for a user whose own tenant is {@code userTenantId}. */
    private Map<String, String> mdcSeenByChain(String tenantHeader, long userTenantId) throws ServletException, IOException {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setTenantId(userTenantId);
        userContextDTO.setId(42L);
        userContextDTO.setUsername("job.user");
        userContextDTO.setIsJobUser(true);
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(internalAssertionService.verify("valid-assertion")).thenReturn(Optional.of(userContextDTO));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_INTERNAL_ASSERTION, "valid-assertion");
        request.addHeader(Constants.HEADER_TENANT_ID, tenantHeader);
        Map<String, String> seen = new HashMap<>();
        FilterChain filterChain = (req, res) -> seen.putAll(MDC.getCopyOfContextMap());

        authenticationFilter.doFilterInternal(request, new MockHttpServletResponse(), filterChain);
        return seen;
    }

    @Test
    void mdcCarriesUserIdAndTenantId_afterSuccessfulAuthentication() throws ServletException, IOException {
        Map<String, String> mdc = mdcSeenByChain("7");

        assertEquals("42", mdc.get(MdcFilter.USER_ID));
        assertEquals("7", mdc.get(MdcFilter.TENANT_ID));
    }

    @Test
    void mdcTenantIdFallsBackToZero_whenTenantHeaderIsNotNumeric() throws ServletException, IOException {
        Map<String, String> mdc = mdcSeenByChain("abc");

        assertEquals("42", mdc.get(MdcFilter.USER_ID));
        assertEquals("0", mdc.get(MdcFilter.TENANT_ID));
    }

    @Test
    void mdcTenantIdUsesTheUsersOwnTenant_whenTheRequestNamesNoTenant() throws ServletException, IOException {
        Map<String, String> mdc = mdcSeenByChain("abc", 2L);

        assertEquals("42", mdc.get(MdcFilter.USER_ID));
        assertEquals("2", mdc.get(MdcFilter.TENANT_ID));
    }

    @Test
    void mdcTenantIdKeepsTheSelectedTenant_overTheUsersOwnTenant() throws ServletException, IOException {
        Map<String, String> mdc = mdcSeenByChain("7", 2L);

        assertEquals("7", mdc.get(MdcFilter.TENANT_ID));
    }

    @Test
    void mdcTenantIdFallbackDoesNotChangeTheTenantTheServiceUses() throws ServletException, IOException {
        mdcSeenByChain("abc", 2L);

        // the log field falls back to the user's tenant, but the selected-tenant context the service uses stays 0
        assertEquals(0L, com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder.get());
    }

    @Test
    void internalAssertionHolder_isClearedOnOpenUriBypass() throws ServletException, IOException {
        HashOperations<String, String, Map<String, List<String>>> openUriHashOps = redisOpenUriTemplate.opsForHash();
        Map<String, List<String>> methodMap = Map.of("GET", List.of("/public-endpoint"));
        when(openUriHashOps.entries(Constants.OPEN_URI_KEY)).thenReturn(Map.of(authenticationFilter.getServiceName(), methodMap));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/public-endpoint");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        authenticationFilter.doFilterInternal(request, response, filterChain);

        assertNull(InternalAssertionContextHolder.get());
    }

    @Test
    void internalAssertionHolder_isClearedAfterSuccessfulInternalAssertionAuth() throws ServletException, IOException {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("job.user");
        userContextDTO.setIsJobUser(true);
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(internalAssertionService.verify("valid-assertion")).thenReturn(Optional.of(userContextDTO));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_INTERNAL_ASSERTION, "valid-assertion");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        authenticationFilter.doFilterInternal(request, response, filterChain);

        assertNull(InternalAssertionContextHolder.get());
    }

    @Test
    void internalAssertion_flagOff_stillRunsApiRoleCheck() {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("plain.user");
        userContextDTO.setIsJobUser(false);
        userContextDTO.setIsSuperUser(false);
        userContextDTO.setRoles(List.of());
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(internalAssertionService.verify("valid-assertion")).thenReturn(Optional.of(userContextDTO));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_INTERNAL_ASSERTION, "valid-assertion");

        assertThrows(Exception.class, () -> authenticationFilter.doFilterInternal(
                request, new MockHttpServletResponse(), new MockFilterChain()));

        assertNull(InternalAssertionContextHolder.get());
    }

    @Test
    void internalAssertion_flagOn_skipsApiRoleCheck_forRoleWithNoPermissionRows() {
        org.springframework.test.util.ReflectionTestUtils.setField(
                authenticationFilter, "skipRoleCheckForInternalAssertion", true);
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("plain.user");
        userContextDTO.setIsJobUser(false);
        userContextDTO.setIsSuperUser(false);
        userContextDTO.setRoles(List.of());
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(internalAssertionService.verify("valid-assertion")).thenReturn(Optional.of(userContextDTO));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_INTERNAL_ASSERTION, "valid-assertion");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        // Empty api_role_permission would reject this user on the bearer path; a valid assertion means
        // the entry service already authorized the caller (UHIS-3562).
        assertDoesNotThrow(() -> authenticationFilter.doFilterInternal(request, response, filterChain));

        assertNull(InternalAssertionContextHolder.get());
    }

    /**
     * UHIS-3586: all 12 roles formerly in {@code MOBILE_APP_ROLES}/{@code WEB_BYPASS_ROLES} used to
     * skip {@code isValidRoleExist} entirely regardless of {@code api_role_permission}. With the
     * bypass retired, a bearer-token request from any of them must be rejected exactly like any
     * other role when no permission row grants it - confirmed here, per role, against an empty
     * permission table (the default stub from {@link #setUp()}).
     */
    @org.junit.jupiter.params.ParameterizedTest(name = "{0}")
    @org.junit.jupiter.params.provider.MethodSource("formerBypassRoleEndpoints")
    void bearerTokenAuth_noLongerBypassesRoleCheck_forFormerBypassRole(
            String roleName, String method, String apiPattern, String concreteUri, String service) {
        UserContextHolder.getUserDto().setId(1L);
        com.mdtlabs.coreplatform.commonservice.common.model.entity.Role role =
                new com.mdtlabs.coreplatform.commonservice.common.model.entity.Role();
        role.setName(roleName);

        UserContextDTO user = new UserContextDTO();
        user.setUsername(roleName.toLowerCase() + ".user");
        user.setIsJobUser(false);
        user.setIsSuperUser(false);
        user.setRoles(List.of(role));
        user.setOrganizationIds(java.util.Set.of());
        when(authServiceApiInterface.validateToken(anyString(), any(), any()))
                .thenReturn(new ContextsDTO(user, null));

        MockHttpServletRequest request = new MockHttpServletRequest(method, concreteUri);
        request.addHeader("Authorization", "Bearer some-external-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        assertThrows(Validation.class,
                () -> authenticationFilter.doFilterInternal(request, response, filterChain));
    }

    /**
     * UHIS-3586 counterpart to {@link #bearerTokenAuth_noLongerBypassesRoleCheck_forFormerBypassRole}:
     * each former bypass role must still succeed once it's an explicitly permitted role on a
     * matching {@code api_role_permission} row - the retirement rejects unpermitted access, not all
     * access. Each (role, method, api, service) tuple is the role's own real grant from the
     * UHIS-3562 inventory migration, not a made-up endpoint.
     */
    @org.junit.jupiter.params.ParameterizedTest(name = "{0}")
    @org.junit.jupiter.params.provider.MethodSource("formerBypassRoleEndpoints")
    void bearerTokenAuth_succeedsForFormerBypassRole_withMatchingPermissionRow(
            String roleName, String method, String apiPattern, String concreteUri, String service)
            throws ServletException, IOException {
        UserContextHolder.getUserDto().setId(1L);
        com.mdtlabs.coreplatform.commonservice.common.model.entity.Role role =
                new com.mdtlabs.coreplatform.commonservice.common.model.entity.Role();
        role.setName(roleName);

        UserContextDTO user = new UserContextDTO();
        user.setUsername(roleName.toLowerCase() + ".user");
        user.setIsJobUser(false);
        user.setIsSuperUser(false);
        user.setRoles(List.of(role));
        user.setOrganizationIds(java.util.Set.of());
        when(authServiceApiInterface.validateToken(anyString(), any(), any()))
                .thenReturn(new ContextsDTO(user, null));

        com.mdtlabs.coreplatform.commonservice.common.model.entity.ApiRolePermission permissionRow =
                new com.mdtlabs.coreplatform.commonservice.common.model.entity.ApiRolePermission();
        permissionRow.setMethod(method);
        permissionRow.setApi(apiPattern);
        permissionRow.setRoles(List.of(roleName));
        permissionRow.setServiceName(service);
        permissionRow.setType(Constants.API_PERMISSION);
        // Must be type-specific: this repository method is also used to build the OPEN_URI map, and
        // an anyString() matcher here would make a literal (non-wildcard) api value like
        // "/category/list" register as an open URI too (substring-matches its own concrete request),
        // skipping authentication entirely instead of exercising the role check this test is for.
        when(apiRolePermissionRepository.findByServiceNameAndTypeAndIsActiveTrueAndIsDeletedFalse(anyString(), eq(Constants.API_PERMISSION)))
                .thenReturn(List.of(permissionRow));

        MockHttpServletRequest request = new MockHttpServletRequest(method, concreteUri);
        request.addHeader("Authorization", "Bearer some-external-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        authenticationFilter.doFilterInternal(request, response, filterChain);

        assertEquals(roleName.toLowerCase() + ".user", UserContextHolder.getUserDto().getUsername());
    }

    /**
     * One real (role, method, api pattern, concrete request URI, service) tuple per one of the 12
     * roles UHIS-3586 moved off the AuthenticationFilter bypass, taken from the role's own grant in
     * the UHIS-3562 inventory (pass2/missing_rows_by_role_v3.csv) and the migration that applied it.
     */
    private static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> formerBypassRoleEndpoints() {
        return java.util.stream.Stream.of(
                org.junit.jupiter.params.provider.Arguments.of("AREA_MANAGER", "GET", "/designation/list/*", "/designation/list/1", "ADMIN_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("DIVISIONAL_MANAGER", "GET", "/designation/list/*", "/designation/list/1", "ADMIN_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("HO", "GET", "/designation/list/*", "/designation/list/1", "ADMIN_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("SUPER_ADMIN", "GET", "/category/list", "/category/list", "ADMIN_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("NURSE", "POST", "/medication/search", "/medication/search", "ADMIN_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("CHCP", "POST", "/offline-sync/create", "/offline-sync/create", "OFFLINE_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("FO", "POST", "/offline-sync/create", "/offline-sync/create", "OFFLINE_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("PO", "POST", "/offline-sync/create", "/offline-sync/create", "OFFLINE_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("SHASTIYA_KORMI", "POST", "/offline-sync/follow-ups", "/offline-sync/follow-ups", "OFFLINE_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("HE", "GET", "/call-register", "/call-register", "SPICE_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("TECHNICAL_TELECOUNSELOR", "GET", "/call-register", "/call-register", "SPICE_SERVICE"),
                org.junit.jupiter.params.provider.Arguments.of("NON_TECHNICAL_TELECOUNSELOR", "GET", "/call-register", "/call-register", "SPICE_SERVICE")
        );
    }

    @Test
    void fallsBackToFullValidation_whenInternalAssertionHeaderMissing() throws ServletException, IOException {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("job.user");
        userContextDTO.setIsJobUser(true);
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(authServiceApiInterface.validateToken(anyString(), any(), any()))
                .thenReturn(new ContextsDTO(userContextDTO, null));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader("Authorization", "Bearer some-external-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(internalAssertionService, never()).verify(anyString());
        verify(authServiceApiInterface).validateToken("Bearer some-external-token", null, null);
        assertNull(InternalAssertionContextHolder.get());
        assertNotNull(UserContextHolder.getUserDto());
        assertEquals("job.user", UserContextHolder.getUserDto().getUsername());
    }

    @Test
    void fallsBackToFullValidation_whenInternalAssertionHeaderInvalidOrExpired() throws ServletException, IOException {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("job.user");
        userContextDTO.setIsJobUser(true);
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(internalAssertionService.verify("expired-or-invalid-assertion")).thenReturn(Optional.empty());
        when(authServiceApiInterface.validateToken(anyString(), any(), any()))
                .thenReturn(new ContextsDTO(userContextDTO, null));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_INTERNAL_ASSERTION, "expired-or-invalid-assertion");
        request.addHeader("Authorization", "Bearer some-external-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(internalAssertionService).verify("expired-or-invalid-assertion");
        verify(authServiceApiInterface).validateToken("Bearer some-external-token", null, null);
        assertNull(InternalAssertionContextHolder.get());
        assertNotNull(UserContextHolder.getUserDto());
        assertEquals("job.user", UserContextHolder.getUserDto().getUsername());
    }

    @Test
    void userContextHolder_isPopulatedAfterSuccessfulInternalAssertionAuth() throws ServletException, IOException {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("job.user");
        userContextDTO.setIsJobUser(true);
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(internalAssertionService.verify("valid-assertion")).thenReturn(Optional.of(userContextDTO));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_INTERNAL_ASSERTION, "valid-assertion");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        authenticationFilter.doFilterInternal(request, response, filterChain);

        assertNotNull(UserContextHolder.getUserDto());
        assertEquals("job.user", UserContextHolder.getUserDto().getUsername());
    }

    @Test
    void internalAssertionAuth_adoptsGenuineInboundBearerToken_whenPresent() throws ServletException, IOException {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("plain.user");
        userContextDTO.setIsJobUser(true);
        userContextDTO.setAuthorization("internal-assertion-placeholder");
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(internalAssertionService.verify("valid-assertion")).thenReturn(Optional.of(userContextDTO));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_INTERNAL_ASSERTION, "valid-assertion");
        request.addHeader("Authorization", "Bearer real-live-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        authenticationFilter.doFilterInternal(request, response, filterChain);

        assertEquals("real-live-token", UserContextHolder.getUserDto().getAuthorization());
    }

    @Test
    void internalAssertionAuth_keepsPlaceholderAuthorization_whenNoBearerHeaderPresent() throws ServletException, IOException {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("plain.user");
        userContextDTO.setIsJobUser(true);
        userContextDTO.setAuthorization("internal-assertion-placeholder");
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(internalAssertionService.verify("valid-assertion")).thenReturn(Optional.of(userContextDTO));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_INTERNAL_ASSERTION, "valid-assertion");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        authenticationFilter.doFilterInternal(request, response, filterChain);

        assertEquals("internal-assertion-placeholder", UserContextHolder.getUserDto().getAuthorization());
    }

    @Test
    void doLogApi() throws ServletException, IOException {
        //given
        ContentCachingRequestWrapper requestWrapper = getContentCachingRequestWrapper();
        ContentCachingResponseWrapper responseWrapper = getContentCachingResponseWrapper();
        FilterChain filterChain = new MockFilterChain();

        //then
        authenticationFilter.doLogApi(requestWrapper, responseWrapper, filterChain);
        assertNotNull(getContentCachingRequestWrapper().getRequest());
        assertNotNull(getContentCachingResponseWrapper().getResponse());
        assertNotNull(filterChain);
    }

    @Test
    void doLogApi_endsTheRequestNormally_whenTheClientDisconnectsDuringTheChain() {
        ContentCachingRequestWrapper requestWrapper = getContentCachingRequestWrapper();
        ContentCachingResponseWrapper responseWrapper = getContentCachingResponseWrapper();
        FilterChain filterChain = (req, res) -> {
            throw new ClientAbortException(new IOException("Connection reset by peer"));
        };

        assertDoesNotThrow(() -> authenticationFilter.doLogApi(requestWrapper, responseWrapper, filterChain));
    }

    @Test
    void doLogApi_endsTheRequestNormally_whenTheClientDisconnectsWhileTheBodyIsCopied() {
        ContentCachingRequestWrapper requestWrapper = getContentCachingRequestWrapper();
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(new MockHttpServletResponse()) {
            @Override
            public void copyBodyToResponse() throws IOException {
                throw new ClientAbortException(new IOException("Connection reset by peer"));
            }
        };

        FilterChain filterChain = new MockFilterChain();

        assertDoesNotThrow(() -> authenticationFilter.doLogApi(requestWrapper, responseWrapper, filterChain));
    }

    @Test
    void doLogApi_propagatesADownstreamFailureUnchanged() {
        ContentCachingRequestWrapper requestWrapper = getContentCachingRequestWrapper();
        ContentCachingResponseWrapper responseWrapper = getContentCachingResponseWrapper();
        ServletException downstream = new ServletException("the controller failed");
        FilterChain filterChain = (req, res) -> {
            throw downstream;
        };

        assertSame(downstream, assertThrows(ServletException.class,
                () -> authenticationFilter.doLogApi(requestWrapper, responseWrapper, filterChain)));
    }

    /**
     * UHIS-2990: while the admin-service Shasthya Shebika lookup hung for 133-300 s, the web app gave up first, so
     * writing the finished response threw {@link ClientAbortException}. The filter used to catch that together with
     * the authentication work and rethrow {@code Validation(20001)} "Dont have a permission", which APM recorded as
     * a 5xx even though the request itself had succeeded.
     */
    @Test
    void clientDisconnect_isNotReportedAsAnAuthenticationFailure() {
        stubSuccessfulJobUserValidation();
        MockHttpServletRequest request = authenticatedRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = (req, res) -> {
            throw new ClientAbortException(new IOException("Connection reset by peer"));
        };

        assertDoesNotThrow(() -> authenticationFilter.doFilterInternal(request, response, filterChain));
        assertNull(InternalAssertionContextHolder.get());
    }

    @Test
    void downstreamFailure_isNotRelabelledAsAnAuthenticationFailure() {
        stubSuccessfulJobUserValidation();
        MockHttpServletRequest request = authenticatedRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        IllegalStateException downstream = new IllegalStateException("the controller failed");
        FilterChain filterChain = (req, res) -> {
            throw downstream;
        };

        assertSame(downstream, assertThrows(IllegalStateException.class,
                () -> authenticationFilter.doFilterInternal(request, response, filterChain)));
        assertNull(InternalAssertionContextHolder.get());
    }

    @Test
    void aGenuineAuthenticationFailureIsStillReportedAsOne() {
        when(authServiceApiInterface.validateToken(anyString(), any(), any()))
                .thenThrow(new IllegalStateException("auth-service rejected the token"));
        MockHttpServletRequest request = authenticatedRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        assertThrows(Validation.class,
                () -> authenticationFilter.doFilterInternal(request, response, filterChain));
        assertNull(InternalAssertionContextHolder.get());
    }

    /**
     * UHIS-3147: the role-check's own API-permission lookup (Redis cache miss -> DB) used to be caught by
     * the same outer try/catch as the auth-service call and relabelled as {@code Validation(20001)}, so a
     * real outage here was reported (and logged) as "doesn't have permission" instead of the 500 it is.
     * {@link #aGenuineAuthenticationFailureIsStillReportedAsOne} covers the call that must still be wrapped;
     * this covers the calls after it that must not be.
     */
    @Test
    void permissionLookupFailure_isNotRelabelledAsAnAuthenticationFailure() {
        stubSuccessfulJobUserValidation();
        IllegalStateException dbOutage = new IllegalStateException("permission DB unreachable");
        when(apiRolePermissionRepository.findByServiceNameAndTypeAndIsActiveTrueAndIsDeletedFalse(anyString(), anyString()))
                .thenThrow(dbOutage);
        MockHttpServletRequest request = authenticatedRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        assertSame(dbOutage, assertThrows(IllegalStateException.class,
                () -> authenticationFilter.doFilterInternal(request, response, filterChain)));
        assertNull(InternalAssertionContextHolder.get());
    }

    private void stubSuccessfulJobUserValidation() {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setUsername("job.user");
        userContextDTO.setIsJobUser(true);
        userContextDTO.setOrganizationIds(java.util.Set.of());
        when(authServiceApiInterface.validateToken(anyString(), any(), any()))
                .thenReturn(new ContextsDTO(userContextDTO, null));
    }

    private MockHttpServletRequest authenticatedRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/user/details/79");
        request.addHeader("Authorization", "Bearer some-external-token");
        return request;
    }

    private ContentCachingRequestWrapper getContentCachingRequestWrapper() {
        return new ContentCachingRequestWrapper(new MockHttpServletRequest(), 1024);
    }

    private ContentCachingResponseWrapper getContentCachingResponseWrapper() {
        return new ContentCachingResponseWrapper(new MockHttpServletResponse());
    }

    @Test
    void beforeRequest() throws IOException {
        //given
        ContentCachingRequestWrapper requestWrapper = mock(ContentCachingRequestWrapper.class);
        ContentCachingResponseWrapper responseWrapper = mock(ContentCachingResponseWrapper.class);

        //when
        when(requestWrapper.getContentAsByteArray()).thenReturn(new byte[]{'a','b'});
        when(requestWrapper.getCharacterEncoding()).thenReturn("ISO-8859-1");

        //then
        authenticationFilter.beforeRequest(requestWrapper, responseWrapper);
        verify(requestWrapper, atLeastOnce()).getContentAsByteArray();
    }

    @Test
    void afterRequest() {
        //given
        ContentCachingRequestWrapper requestWrapper = mock(ContentCachingRequestWrapper.class);
        ContentCachingResponseWrapper responseWrapper = mock(ContentCachingResponseWrapper.class);

        //when
        when(requestWrapper.getContentAsByteArray()).thenReturn(new byte[]{'a','b'});
        when(requestWrapper.getContentType()).thenReturn("application/json");
        when(responseWrapper.getContentType()).thenReturn("application/json");
        when(requestWrapper.getCharacterEncoding()).thenReturn("ISO-8859-1");
        when(responseWrapper.getStatus()).thenReturn(200);
        when(responseWrapper.getContentAsByteArray()).thenReturn(new byte[]{'a','b'});
        when(requestWrapper.getRemoteAddr()).thenReturn("aa");
        when(responseWrapper.getCharacterEncoding()).thenReturn("ISO-8859-1");

        //then
        authenticationFilter.afterRequest(requestWrapper, responseWrapper);
        verify(requestWrapper, atLeastOnce()).getContentAsByteArray();
    }

    private MockHttpServletResponse webRequestWithAuthCookie(boolean withSessionMarker) throws ServletException, IOException {
        UserContextDTO user = new UserContextDTO();
        user.setUsername("job.user");
        user.setIsJobUser(true);
        user.setOrganizationIds(java.util.Set.of());
        when(authServiceApiInterface.validateToken(anyString(), any(), any())).thenReturn(new ContextsDTO(user, null));
        org.springframework.test.util.ReflectionTestUtils.setField(authenticationFilter, "authTokenLimit", 240L);
        org.springframework.test.util.ReflectionTestUtils.setField(authenticationFilter, "domainName", "localhost");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/protected-endpoint");
        request.addHeader(Constants.HEADER_CLIENT, Constants.CLIENT_WEB);
        String token = java.util.Base64.getEncoder().encodeToString("Bearer some-token".getBytes());
        if (withSessionMarker) {
            request.setCookies(new jakarta.servlet.http.Cookie(Constants.AUTH_COOKIE_NAME, token),
                    new jakarta.servlet.http.Cookie(Constants.AUTH_SESSION_MARKER_COOKIE_NAME, "1"));
        } else {
            request.setCookies(new jakarta.servlet.http.Cookie(Constants.AUTH_COOKIE_NAME, token));
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        authenticationFilter.doFilterInternal(request, response, new MockFilterChain());
        return response;
    }

    @Test
    void authCookieReissue_staysSessionOnly_whenLoginWasWithoutRememberMe() throws ServletException, IOException {
        MockHttpServletResponse response = webRequestWithAuthCookie(true);

        String header = response.getHeaders("Set-Cookie").stream()
                .filter(h -> h.startsWith(Constants.AUTH_COOKIE_NAME + "=")).findFirst().orElseThrow();
        org.junit.jupiter.api.Assertions.assertFalse(header.contains("Max-Age"), header);
        org.junit.jupiter.api.Assertions.assertTrue(header.contains("HttpOnly") && header.contains("Secure"));
    }

    @Test
    void authCookieReissue_keepsSlidingLifetime_forRememberMeAndLegacyLogins() throws ServletException, IOException {
        MockHttpServletResponse response = webRequestWithAuthCookie(false);

        String header = response.getHeaders("Set-Cookie").stream()
                .filter(h -> h.startsWith(Constants.AUTH_COOKIE_NAME + "=")).findFirst().orElseThrow();
        org.junit.jupiter.api.Assertions.assertTrue(header.contains("Max-Age=14400"), header);
    }

    /**
     * UHIS-3147: exactly one INFO access line per authenticated request, carrying a templated,
     * low-cardinality route (numeric/UUID segments collapsed to {@code {id}}) rather than the raw URI.
     */
    @Test
    void accessLine_isLoggedExactlyOnce_withUriTemplatedAndNumericSegmentsCollapsed() {
        stubSuccessfulJobUserValidation();
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/user/details/79/"
                + UUID.randomUUID());
        request.addHeader("Authorization", "Bearer some-external-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        List<String> infoLines = captureInfoLogs(
                () -> authenticationFilter.doFilterInternal(request, response, filterChain));

        assertEquals(1, infoLines.size(), infoLines.toString());
        String line = infoLines.get(0);
        org.junit.jupiter.api.Assertions.assertTrue(line.contains("/user/details/{id}/{id}"), line);
        org.junit.jupiter.api.Assertions.assertFalse(line.contains("/79/"), line);
        org.junit.jupiter.api.Assertions.assertTrue(line.contains("status=200"), line);
        org.junit.jupiter.api.Assertions.assertTrue(line.contains("userId=job.user"), line);
    }

    /** UHIS-3147: /health-check never produces an access line - it returns before authentication even starts. */
    @Test
    void accessLine_isNotLogged_forHealthCheck() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/health-check");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        List<String> infoLines = captureInfoLogs(
                () -> authenticationFilter.doFilterInternal(request, response, filterChain));

        assertEquals(List.of(), infoLines);
    }

    /** UHIS-3147: actuator probes are authenticated as usual but never worth an access line, given polling frequency. */
    @Test
    void accessLine_isNotLogged_forActuatorProbe() {
        stubSuccessfulJobUserValidation();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        request.addHeader("Authorization", "Bearer some-external-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        List<String> infoLines = captureInfoLogs(
                () -> authenticationFilter.doFilterInternal(request, response, filterChain));

        assertEquals(List.of(), infoLines);
    }

    /**
     * UHIS-3147: a thrown exception still produces exactly one access line (from {@code
     * doFilterInternal}'s catch block), carrying the exception's class name since the logged status is
     * always 500 (this filter runs ahead of the {@code DispatcherServlet}, so {@code
     * ServicesExceptionHandler} never actually sees - or reclassifies - what is thrown here).
     */
    @Test
    void accessLine_onException_logsStatus500AndTheExceptionClass() {
        when(authServiceApiInterface.validateToken(anyString(), any(), any()))
                .thenThrow(new IllegalStateException("auth-service rejected the token"));
        MockHttpServletRequest request = authenticatedRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        List<String> infoLines = captureInfoLogs(() -> assertThrows(Validation.class,
                () -> authenticationFilter.doFilterInternal(request, response, filterChain)));

        assertEquals(1, infoLines.size(), infoLines.toString());
        String line = infoLines.get(0);
        org.junit.jupiter.api.Assertions.assertTrue(line.contains("status=500"), line);
        org.junit.jupiter.api.Assertions.assertTrue(line.contains("error=Validation"), line);
    }

    /**
     * UHIS-3147: a failed token validation must leave a diagnostic trace of *why* - Validation(20001)
     * itself swallows the cause, so without this the access line's status=500 is the only trace left,
     * indistinguishable from an auth-service outage.
     */
    @Test
    void failedTokenValidation_logsTheCauseAtWarnLevel() {
        IllegalStateException authServiceOutage = new IllegalStateException("auth-service unreachable");
        when(authServiceApiInterface.validateToken(anyString(), any(), any())).thenThrow(authServiceOutage);
        MockHttpServletRequest request = authenticatedRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain filterChain = new MockFilterChain();

        List<String> warnLines = captureWarnLogs(() -> assertThrows(Validation.class,
                () -> authenticationFilter.doFilterInternal(request, response, filterChain)));

        org.junit.jupiter.api.Assertions.assertTrue(
                warnLines.stream().anyMatch(l -> l.contains("auth-service unreachable")), warnLines.toString());
    }

    private interface ThrowingAction {
        void run() throws ServletException, IOException;
    }

    private List<String> captureInfoLogs(ThrowingAction action) {
        return captureLogs(action, ch.qos.logback.classic.Level.INFO);
    }

    private List<String> captureWarnLogs(ThrowingAction action) {
        return captureLogs(action, ch.qos.logback.classic.Level.WARN);
    }

    /**
     * Attaches a throwaway appender to {@link AuthenticationFilter}'s own logger for the duration of
     * {@code action}, capturing every formatted message logged at exactly {@code level} (e.g. the
     * access line itself is INFO, but the same request can also emit a WARN for its cause - keeping
     * the two apart is the point of {@link #captureInfoLogs} vs. {@link #captureWarnLogs}). The
     * production code logs through {@code org.apache.logging.log4j.LogManager}, which this module
     * routes to SLF4J/Logback (see {@code log4j-to-slf4j} on the classpath), so attaching directly to
     * the Logback logger of the same name observes exactly what the filter emits.
     */
    private List<String> captureLogs(ThrowingAction action, ch.qos.logback.classic.Level level) {
        ch.qos.logback.classic.Logger logbackLogger =
                (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(AuthenticationFilter.class);
        List<String> messages = new CopyOnWriteArrayList<>();
        AppenderBase<ILoggingEvent> appender = new AppenderBase<>() {
            @Override
            protected void append(ILoggingEvent event) {
                if (level.equals(event.getLevel())) {
                    messages.add(event.getFormattedMessage());
                }
            }
        };
        appender.setName("capturing-" + UUID.randomUUID());
        appender.start();
        logbackLogger.addAppender(appender);
        try {
            action.run();
        } catch (ServletException | IOException e) {
            throw new RuntimeException(e);
        } finally {
            logbackLogger.detachAppender(appender);
            appender.stop();
        }
        return messages;
    }

}
