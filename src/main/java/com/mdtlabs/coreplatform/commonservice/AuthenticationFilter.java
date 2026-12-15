package com.mdtlabs.coreplatform.commonservice;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.Getter;
import lombok.Setter;
import org.apache.catalina.connector.ClientAbortException;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.mdtlabs.coreplatform.commonservice.apiinterface.AuthServiceApiInterface;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.CustomDateSerializer;
import com.mdtlabs.coreplatform.commonservice.common.contexts.InternalAssertionContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserTenantsContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.Validation;
import com.mdtlabs.coreplatform.commonservice.common.logger.MdcFilter;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.ApiRolePermission;
import com.mdtlabs.coreplatform.commonservice.common.repository.ApiRolePermissionRepository;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;

/**
 * <p>
 * Used to do internal filter on token validation
 * </p>
 *
 * @author Nandhakumar created on Feb 05, 2024
 */
@Component
public class AuthenticationFilter extends OncePerRequestFilter {

    /** Upper bound on the request body cached for logging; larger bodies are still passed through, just not fully cached. */
    private static final int REQUEST_CACHE_LIMIT_BYTES = 1024 * 1024;

    private static final Pattern UUID_SEGMENT = Pattern.compile(
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    private final AuthServiceApiInterface authServiceApiInterface;

    private final RedisTemplate<String, Map<String, Map<String, List<String>>>> redisApiPermissionTemplate;

    private final RedisTemplate<String, Map<String, List<String>>> redisOpenUriTemplate;

    private final ApiRolePermissionRepository apiRolePermissionRepository;

    private final InternalAssertionService internalAssertionService;

    @Setter
    @Getter
    private String serviceName = Constants.AUTH_SERVICE;

    @Value("${app.domain-name:}")
    private String domainName;

    @Value("${app.environment:}")
    private String environment;

    @Value("${app.auth-token-time-limit-in-minutes}")
    private Long authTokenLimit;

    // UHIS-3562: off = a valid internal assertion still goes through the API role check (previous behaviour).
    // Turn on per environment only once the gateway strips client-sent X-Internal-Assertion.
    @Value("${app.internal-assertion.skip-role-check:false}")
    private boolean skipRoleCheckForInternalAssertion;

    private static final List<MediaType> VISIBLE_TYPES = Arrays.asList(MediaType.valueOf(Constants.TEXT),
            MediaType.APPLICATION_FORM_URLENCODED, MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML,
            MediaType.valueOf(Constants.APPLICATIONJSON), MediaType.valueOf(Constants.APPLICATION_XML), MediaType.MULTIPART_FORM_DATA);

    org.apache.logging.log4j.Logger log = LogManager.getLogger(AuthenticationFilter.class);

    public AuthenticationFilter(AuthServiceApiInterface authServiceApiInterface, RedisTemplate<String, Map<String, Map<String, List<String>>>> redisApiPermissionTemplate, RedisTemplate<String, Map<String, List<String>>> redisOpenUriTemplate, ApiRolePermissionRepository apiRolePermissionRepository, InternalAssertionService internalAssertionService) {
        this.authServiceApiInterface = authServiceApiInterface;
        this.redisApiPermissionTemplate = redisApiPermissionTemplate;
        this.redisOpenUriTemplate = redisOpenUriTemplate;
        this.apiRolePermissionRepository = apiRolePermissionRepository;
        this.internalAssertionService = internalAssertionService;
    }

    /**
     * <p>
     * This is a Java function that filters incoming HTTP requests and checks for valid authentication
     * tokens before allowing access to protected resources.
     * </p>
     *
     * @param request     - An object representing the HTTP request made by the client.
     * @param response    - The HttpServletResponse object represents the response that will be sent back to
     *                    the client after the request has been processed
     * @param filterChain - The filterChain parameter is an object that represents the chain of filters
     *                    that will be applied to the request and response
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String requestUri = request.getRequestURI();
        String method = request.getMethod();

        if (isUnauthenticatedHealthCheckRequest(request)) {
            proceedWithoutToken(filterChain, request, response);
            return;
        }

        long startTime = System.currentTimeMillis();
        try {
            if (isOpenUri(request)) {
                proceedWithoutToken(filterChain, request, response);
                logAccess(method, requestUri, response.getStatus(), startTime, null);
            } else {
                authenticateAndProceed(request, response, filterChain, requestUri, startTime);
            }
        } catch (Exception e) {
            logAccess(method, requestUri, resolveStatusForLog(), startTime, null, e.getClass().getSimpleName());
            throw e;
        }
    }

    /**
     * Logs the single consolidated INFO access line for the request. Called exactly once per
     * non-health-check request: on the success path from {@link #doFilterInternal}, {@link
     * #authenticateAndProceed} or {@link #authenticateViaInternalAssertion}, or on the failure path
     * from {@link #doFilterInternal}'s catch block. Actuator probes still go through the normal
     * authentication/authorization checks (some, like prometheus, are not an open URI), but are
     * never worth an access line given how often they're polled.
     */
    private void logAccess(String method, String requestUri, int status, long startTime, String userId) {
        logAccess(method, requestUri, status, startTime, userId, null);
    }

    /**
     * {@code error} is the thrown exception's simple class name, only ever set from the {@link
     * #doFilterInternal} catch block. {@code status} on that path is {@link #resolveStatusForLog}'s
     * best guess (see its own doc), so the exception class is what actually lets a 500-labelled line
     * be told apart from another; omitted on the success path, where it would always be null anyway.
     */
    private void logAccess(String method, String requestUri, int status, long startTime, String userId, String error) {
        if (isActuatorProbe(requestUri) || !log.isInfoEnabled()) {
            return;
        }
        String template = toUriTemplate(requestUri);
        long durationMs = System.currentTimeMillis() - startTime;
        if (StringUtils.isNotBlank(error)) {
            log.info("{} {} status={} durationMs={} userId={} error={}", method, template, status, durationMs, userId, error);
        } else {
            log.info("{} {} status={} durationMs={} userId={}", method, template, status, durationMs, userId);
        }
    }

    private static boolean isActuatorProbe(String requestUri) {
        String uri = requestUri;
        int q = uri.indexOf('?');
        if (q >= 0) {
            uri = uri.substring(0, q);
        }
        return uri.contains("/actuator/");
    }

    /**
     * Collapses numeric and UUID path segments to {@code {id}} so the access line carries a low-cardinality
     * route shape (e.g. {@code /user/details/{id}}) instead of one distinct string per request - the same
     * problem the removed per-request permission/role logging had, just one line lower.
     */
    private static String toUriTemplate(String requestUri) {
        if (StringUtils.isBlank(requestUri)) {
            return requestUri;
        }
        String uri = requestUri;
        int q = uri.indexOf('?');
        if (q >= 0) {
            uri = uri.substring(0, q);
        }
        StringBuilder template = new StringBuilder();
        for (String segment : uri.split(Constants.FORWARD_SLASH)) {
            if (segment.isEmpty()) {
                continue;
            }
            template.append(Constants.FORWARD_SLASH).append(isIdLikeSegment(segment) ? "{id}" : segment);
        }
        return template.isEmpty() ? Constants.FORWARD_SLASH : template.toString();
    }

    private static boolean isIdLikeSegment(String segment) {
        return segment.chars().allMatch(Character::isDigit) || UUID_SEGMENT.matcher(segment).matches();
    }

    /**
     * HTTP status for the access line when an exception is thrown out of this filter. {@code
     * ServicesExceptionHandler}'s {@code @ControllerAdvice} - the thing that maps {@link Validation}
     * to 400 - only sees exceptions raised inside a controller method; this filter runs ahead of the
     * {@code DispatcherServlet}, and Spring Security's {@code ExceptionTranslationFilter} only
     * translates {@code AuthenticationException}/{@code AccessDeniedException}, not a plain {@link
     * Validation}. So whatever is thrown here reaches the servlet container uncaught and is reported
     * as 500 regardless of its type; there is deliberately no per-exception-type mapping to invent a
     * 400 that the client never actually receives.
     */
    private static int resolveStatusForLog() {
        return HttpStatus.INTERNAL_SERVER_ERROR.value();
    }

    private void authenticateAndProceed(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain,
            String requestUri, long startTime) throws ServletException, IOException {
        String internalAssertion = request.getHeader(Constants.HEADER_INTERNAL_ASSERTION);
        Optional<UserContextDTO> assertedUser = StringUtils.isNotBlank(internalAssertion)
                ? internalAssertionService.verify(internalAssertion) : Optional.empty();
        if (assertedUser.isPresent()) {
            authenticateViaInternalAssertion(assertedUser.get(), internalAssertion, request, response, filterChain, requestUri, startTime);
            return;
        }

        String token;
        String client = request.getHeader(Constants.HEADER_CLIENT);
        ResponseCookie cookie = null;
        String cookieString = null;

        if (Constants.CLIENT_WEB.equals(client) && !Objects.isNull(request.getCookies()) && Constants.ZERO != request.getCookies().length) {
            cookie = getValidCookie(request);
            cookieString = cookie.toString();
            token = new String(Base64.getDecoder().decode(cookie.getValue()));
        } else {
            token = request.getHeader(HttpHeaders.AUTHORIZATION);
        }
        if (StringUtils.isBlank(token) || !token.startsWith(Constants.BEARER)) {
            throw new Validation(20001);
        }
        String tenantId = request.getHeader(Constants.HEADER_TENANT_ID);
        try {
            ContextsDTO userContexts;
            try {
                userContexts = authServiceApiInterface.validateToken(token, client, cookieString);
            } catch (Exception e) {
                // Any failure of the auth-service round-trip itself (rejection, timeout, network error)
                // means this request cannot be authenticated. Scoped to this call only: failures in the
                // work that follows (role lookup, cookie issuance) are this service's own bugs/outages,
                // not authentication failures, and must not be relabelled as one.
                // Logged once here because Validation(20001) swallows its cause: without this, a token
                // rejection and an auth-service outage/timeout are both reported downstream as the same
                // "doesn't have a permission" with nothing left to tell them apart (UHIS-2990).
                log.warn("Token validation failed: {}", e.toString());
                throw new Validation(20001);
            }
            setAuthenticationInSecurityContext(userContexts, tenantId);
            InternalAssertionContextHolder.set(userContexts.getInternalAssertion());
            boolean isExist = isValidRoleExist(userContexts.getUserDetail(), request);
            if (!isExist) {
                throw new Validation(20001);
            }
            if (Objects.nonNull(cookie)) {
                setCookie(token, response, isSessionOnlyLogin(request));
            }
            doLogApi(wrapRequest(request), wrapResponse(response), filterChain);
            logAccess(request.getMethod(), requestUri, response.getStatus(), startTime, userContexts.getUserDetail().getUsername());
        } finally {
            InternalAssertionContextHolder.clear();
        }
    }

    /**
     * <p>
     * Fast path taken when the inbound request already carries a valid {@code X-Internal-Assertion}:
     * skips the {@code authServiceApiInterface.validateToken()} round-trip to auth-service entirely,
     * and, when {@code app.internal-assertion.skip-role-check} is true, also skips {@link #isValidRoleExist}:
     * a valid signed assertion means the entry service already authorized the caller (UHIS-3562). With the
     * flag off (default) the local role check still runs. Reached whenever an upstream hop's
     * {@code FeignConfig} (or {@code RestTemplateConfig}) forwards the header. Bearer-token requests
     * always keep the role check.
     * </p>
     */
    private void authenticateViaInternalAssertion(UserContextDTO userDto, String internalAssertion, HttpServletRequest request,
            HttpServletResponse response, FilterChain filterChain, String requestUri, long startTime) throws ServletException, IOException {
        String tenantId = request.getHeader(Constants.HEADER_TENANT_ID);
        try {
            adoptInboundBearerTokenIfPresent(userDto, request);
            setAuthenticationInSecurityContext(new ContextsDTO(userDto, null), tenantId);
            InternalAssertionContextHolder.set(internalAssertion);
            if (!skipRoleCheckForInternalAssertion && !isValidRoleExist(userDto, request)) {
                throw new Validation(20001);
            }
            doLogApi(wrapRequest(request), wrapResponse(response), filterChain);
            logAccess(request.getMethod(), requestUri, response.getStatus(), startTime, userDto.getUsername());
        } finally {
            InternalAssertionContextHolder.clear();
        }
    }

    /**
     * <p>
     * The internal assertion's own signed claims never carry a real bearer token - only a
     * non-sensitive placeholder ({@code InternalAssertionService}'s minters swap it in before
     * signing, since the assertion is signed but not encrypted and a live token embedded there
     * would leak to every downstream hop for the assertion's TTL). But the caller that forwarded
     * this assertion may have independently also forwarded its own still-valid bearer token as a
     * genuine {@code Authorization} header on this very request - synchronous callers such as
     * offline-service's {@code resolveDownstreamAuthToken} already do this so the real user's own
     * FHIR-partition scoping is preserved downstream. Adopting that real token here - instead of
     * leaving {@code userDto}'s placeholder in place - means that if this service's own outbound
     * calls later carry an assertion that has since expired, the receiving hop's bearer-validation
     * fallback gets a real, still-valid token instead of a placeholder that can never parse as a
     * JWE.
     * </p>
     */
    private static void adoptInboundBearerTokenIfPresent(UserContextDTO userDto, HttpServletRequest request) {
        String inboundAuthorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (StringUtils.isBlank(inboundAuthorization) || !inboundAuthorization.startsWith(Constants.BEARER)) {
            return;
        }
        String rawToken = inboundAuthorization.substring(Constants.BEARER.length());
        if (StringUtils.isNotBlank(rawToken)) {
            userDto.setAuthorization(rawToken);
        }
    }

    /**
     * <p>
     * This method is used to set the expiry time of the cookie and add it to the response.
     * </p>
     *
     * @param authToken The authentication token to set in the cookie.
     * @param response The HTTP response object to which the cookie will be added.
     */
    private void setCookie(String authToken, HttpServletResponse response, boolean sessionOnly) {
        String sameSite = Constants.DEV_ENVIRONMENT.equals(environment)
                ? org.springframework.boot.web.server.Cookie.SameSite.NONE.attributeValue()
                : org.springframework.boot.web.server.Cookie.SameSite.STRICT.attributeValue();
        ResponseCookie.ResponseCookieBuilder cookie = ResponseCookie.from(Constants.AUTH_COOKIE_NAME,
                        Base64.getEncoder().encodeToString(authToken.getBytes()))
                .sameSite(sameSite)
                .domain(domainName)
                .httpOnly(Boolean.TRUE).secure(Boolean.TRUE)
                .path(Constants.FORWARD_SLASH);
        if (!sessionOnly) {
            cookie.maxAge(Duration.ofMinutes(authTokenLimit));
        }
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.build().toString());
    }

    /**
     * Whether the user logged in without Remember me (UHIS-2851): auth-service marks such logins with a
     * session-lifetime {@code AuthSession} cookie, and the AuthCookie must then stay a session cookie.
     */
    private boolean isSessionOnlyLogin(HttpServletRequest request) {
        return Objects.nonNull(request.getCookies()) && Arrays.stream(request.getCookies())
                .anyMatch(c -> Constants.AUTH_SESSION_MARKER_COOKIE_NAME.equals(c.getName()));
    }

    /**
     * <p>
     * This method is used to retrieve a valid authentication cookie from the request.
     * </p>
     *
     * @param request The HTTP request object from which the cookie will be retrieved.
     * @return Cookie The valid authentication cookie.
     * @throws Validation If the authentication cookie is not found or is invalid.
     */
    private ResponseCookie getValidCookie(HttpServletRequest request) {
        Cookie validCookie = Arrays.stream(request.getCookies())
                .filter(cookie -> Constants.AUTH_COOKIE_NAME.equals(cookie.getName()))
                .findAny().orElseThrow(() -> new Validation(20001));
        return ResponseCookie.from(validCookie.getName(), validCookie.getValue())
                .domain(validCookie.getDomain()).httpOnly(validCookie.isHttpOnly()).secure(validCookie.getSecure())
                .maxAge(validCookie.getMaxAge()).path(validCookie.getPath())
                .build();
    }

    /**
     * <p>
     * This method is used to log request and response of api.
     * </p>
     *
     * @param request     {@link ContentCachingRequestWrapper} api request
     * @param response    {@link ContentCachingResponseWrapper} api response
     * @param filterChain {@link FilterChain} the chain proceeding of flow
     * @throws ServletException - servlet exception
     * @throws IOException      - IO exception
     */
    protected void doLogApi(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response, FilterChain filterChain) throws ServletException, IOException {
        try {
            filterChain.doFilter(request, response);
        } catch (ClientAbortException _) {
            logClientDisconnect(request);
        } finally {
            try {
                response.copyBodyToResponse();
            } catch (ClientAbortException _) {
                logClientDisconnect(request);
            }
        }
    }

    /**
     * <p>
     * Records that the caller closed the connection before its response could be written, and lets the request end
     * normally instead of failing it.
     * </p>
     * <p>
     * A slow upstream makes this happen: while {@code /shasthya-shebika/by-shasthya-kormi-id} hung for 133-300 s
     * against a dead admin-service backend, the web app gave up first, so {@code copyBodyToResponse()} wrote to a
     * socket that was already closed (UHIS-2990). The server had done its work and the status was already settled,
     * there is simply nobody left to send it to, so this must not be reported as a server error.
     * </p>
     *
     * @param request {@link ContentCachingRequestWrapper} the request whose caller disconnected
     */
    private void logClientDisconnect(ContentCachingRequestWrapper request) {
        log.info("AuthenticationFilter: client disconnected before the response for {} {} could be written",
                request.getMethod(), request.getRequestURI());
    }

    /**
     * <p>
     * This method is used to log the request details of api.
     * </p>
     *
     * @param request  {@link ContentCachingRequestWrapper} api request
     * @param response {@link ContentCachingResponseWrapper} api response
     * @throws IOException IO exception
     */
    protected void beforeRequest(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response) throws IOException {
        logRequestHeader(request, request.getRemoteAddr() + Constants.LOG_PREFIX_REQUEST);
    }

    /**
     * <p>
     * This method is used to log the response details of api.
     * </p>
     * <p>
     *
     * @param request  {@link ContentCachingRequestWrapper} api request
     * @param response {@link ContentCachingResponseWrapper} api response
     */
    protected void afterRequest(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response) {
        logRequestBody(request, request.getRemoteAddr() + Constants.LOG_PREFIX_REQUEST);
        logResponse(response, request.getRemoteAddr() + Constants.LOG_PREFIX_RESPONSE);
    }

    /**
     * <p>
     * This method is used to log request header details of api.
     * </p>
     *
     * @param request {@link ContentCachingRequestWrapper} api request
     * @param prefix  {@link String} prefix text in log
     * @throws IOException IO exception
     */
    private void logRequestHeader(ContentCachingRequestWrapper request, String prefix) throws IOException {
        log.info("{} {} {}", prefix, request.getMethod(), request.getRequestURI());
        byte[] content = request.getContentAsByteArray();
        String contentString = new String(content, request.getCharacterEncoding());
        Stream.of(contentString.split(Constants.SPLIT_CONTENT)).forEach(line -> log.info("{}", line));
    }

    /**
     * <p>
     * This method is used to log request body details of api.
     * </p>
     *
     * @param request {@link ContentCachingRequestWrapper} api request
     * @param prefix  {@link String} prefix text in log
     */
    private void logRequestBody(ContentCachingRequestWrapper request, String prefix) {
        byte[] content = request.getContentAsByteArray();
        if (content.length > Constants.ZERO) {
            logContent(content, request.getContentType(), request.getCharacterEncoding(), prefix);
        }
    }

    /**
     * <p>
     * This method is used to log response details of api.
     * </p>
     *
     * @param response {@link ContentCachingResponseWrapper} api request
     * @param prefix   {@link String} prefix text in log
     */
    private void logResponse(ContentCachingResponseWrapper response, String prefix) {
        int status = response.getStatus();
        log.info("{} {} {}", prefix, status, HttpStatus.valueOf(status).getReasonPhrase());
        byte[] content = response.getContentAsByteArray();
        if (content.length > Constants.ZERO) {
            logContent(content, response.getContentType(), response.getCharacterEncoding(), prefix);
        }
    }

    /**
     * <p>
     * This method is used to print log on console.
     * </p>
     *
     * @param content         {@link byte[]} log content
     * @param contentType     content type
     * @param contentEncoding content encoding type
     * @param prefix          prefix text in log
     */
    private void logContent(byte[] content, String contentType, String contentEncoding, String prefix) {
        MediaType mediaType = MediaType.valueOf(contentType);
        boolean visible = VISIBLE_TYPES.stream().anyMatch(visibleType -> visibleType.includes(mediaType));
        if (visible) {
            try {
                String contentString = new String(content, contentEncoding);
                boolean logInfo = true;
                logInfo = setLogInfo(contentString, logInfo);
                if (logInfo) {
                    Stream.of(contentString.split(Constants.SPLIT_CONTENT)).forEach(line -> log.info("{}", line));
                }
            } catch (UnsupportedEncodingException _) {
                log.info("{} [{} bytes content]", prefix, content.length);
            }
        } else {
            log.info("{} [{} bytes content]", prefix, content.length);
        }
    }

    /**
     * <p>
     * Sets log information value based on content string.
     * </p>
     *
     * @param contentString content string
     * @param logInfo       true or false
     * @return boolean  true or false
     * @throws JSONException - Json exception
     */
    private boolean setLogInfo(String contentString, boolean logInfo) throws JSONException {
        if (contentString.startsWith("{") && contentString.endsWith("}")) {
            JSONObject json = new JSONObject(contentString);
            if (json.has(Constants.ENTITY_LIST) && json.get(Constants.ENTITY_LIST) instanceof JSONArray jsonArray) {
                JSONArray entityList = jsonArray;
                if (entityList.length() > 1) {
                    logInfo = false;
                }
            }
        }
        return logInfo;
    }

    /**
     * <p>
     * This is method is used to check whether valid role exist or not.
     * </p>
     *
     * @param userDto {@link UserDTO} user DTO
     * @param request - {@link HttpServletRequest} http request data
     * @return Boolean
     */
    private boolean isValidRoleExist(UserContextDTO userDto, HttpServletRequest request) {
        Map<String, Map<String, List<String>>> apiPermissionMap = getApiPermission();
        String requestMethod = request.getMethod();
        String requestUri = request.getRequestURI();
        if (log.isDebugEnabled()) {
            List<String> bearerTokenRoleNames = Objects.nonNull(userDto.getRoles()) ? userDto.getRoles().stream()
                    .map(RoleDTO::getName)
                    .filter(Objects::nonNull)
                    .toList() : List.of();
            log.debug("Checking API permissions for user: {}, method: {}, URI: {}, roles: {}", userDto.getUsername(),
                    requestMethod, requestUri, bearerTokenRoleNames);
        }

        if (hasBypassAccess(userDto)) {
            log.debug("Permission granted via bypass flags for user: {}", userDto.getUsername());
            return true;
        }

        Map<String, List<String>> methodPermissions = apiPermissionMap.get(requestMethod);
        if (Objects.isNull(methodPermissions)) {
            log.warn("No API permission entries configured for method: {}", requestMethod);
        } else if (hasMatchingApiPermission(methodPermissions, requestMethod, requestUri, userDto)) {
            return true;
        }
        log.warn("No matching roles found for user: {} to access API: {} {}", userDto.getUsername(), requestMethod,
                requestUri);
        return false;
    }

    /**
     * Checks whether {@code userDto} bypasses per-API role checks entirely (super user or job user
     * only - UHIS-3586 retired the {@link Constants#MOBILE_APP_ROLES}/{@link Constants#WEB_BYPASS_ROLES}
     * role-name bypass; those roles now go through {@link #hasMatchingApiPermission} like any other role).
     */
    private boolean hasBypassAccess(UserContextDTO userDto) {
        log.debug("Bypass checks -> isSuperUser: {}, isJobUser: {}",
                userDto.getIsSuperUser(), userDto.getIsJobUser());
        return Constants.BOOLEAN_TRUE.equals(userDto.getIsSuperUser()) || Constants.BOOLEAN_TRUE.equals(userDto.getIsJobUser());
    }

    /**
     * Walks the configured API patterns for {@code requestUri}'s HTTP method and returns true as soon
     * as one of {@code userDto}'s roles is permitted on a matching pattern.
     */
    private boolean hasMatchingApiPermission(Map<String, List<String>> methodPermissions, String requestMethod,
            String requestUri, UserContextDTO userDto) {
        String normalizedRequestUri = normalizeUriForPermissionMatch(requestUri);
        AntPathMatcher antPathMatcher = new AntPathMatcher();
        log.debug("Matching API permissions for method: {}, URI: {} (normalized: {})", requestMethod, requestUri,
                normalizedRequestUri);
        for (Map.Entry<String, List<String>> permissionEntry : methodPermissions.entrySet()) {
            String apiPattern = permissionEntry.getKey();
            boolean isDirectMatch = antPathMatcher.match(apiPattern, requestUri);
            boolean isNormalizedMatch = antPathMatcher.match(apiPattern, normalizedRequestUri);
            boolean isLiteralSubPathMatch = matchesLiteralBasePath(apiPattern, requestUri, normalizedRequestUri);
            if (!isDirectMatch && !isNormalizedMatch && !isLiteralSubPathMatch) {
                continue;
            }
            List<String> rolesForApi = permissionEntry.getValue();
            log.debug("Matched API pattern: {} (directMatch={}, normalizedMatch={}, literalSubPathMatch={}), roles: {}",
                    apiPattern, isDirectMatch, isNormalizedMatch, isLiteralSubPathMatch, rolesForApi);
            if (anyRoleMatchesApiPattern(rolesForApi, userDto.getRoles(), apiPattern)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns true and logs the grant as soon as one of {@code roles} is present in
     * {@code rolesForApi}; otherwise logs a debug line for the unmatched pattern and returns false.
     */
    private boolean anyRoleMatchesApiPattern(List<String> rolesForApi, List<RoleDTO> roles, String apiPattern) {
        for (RoleDTO role : roles) {
            if (rolesForApi != null && rolesForApi.contains(role.getName())) {
                log.debug("Permission granted for role : {} on API pattern : {}", role.getName(), apiPattern);
                return true;
            }
        }
        log.debug("Pattern matched but user roles did not match for API pattern: {}", apiPattern);
        return false;
    }

    /**
     * Normalizes gateway-prefixed paths (for example /admin-service/district/list -> /district/list)
     * so API permission patterns stored without service prefix still match.
     */
    private String normalizeUriForPermissionMatch(String requestUri) {
        if (StringUtils.isBlank(requestUri) || Constants.FORWARD_SLASH.equals(requestUri)) {
            return requestUri;
        }
        String normalized = requestUri.startsWith(Constants.FORWARD_SLASH) ? requestUri : Constants.FORWARD_SLASH + requestUri;
        String servicePrefix = Constants.FORWARD_SLASH + serviceName.toLowerCase().replace(Constants.UNDER_SCORE, Constants.HYPHEN);
        if (normalized.startsWith(servicePrefix + Constants.FORWARD_SLASH)) {
            return normalized.substring(servicePrefix.length());
        }
        return normalized;
    }

    /**
     * When DB patterns omit path variables (e.g. {@code /organization/details}) but the real request is
     * {@code /organization/details/2}, AntPathMatcher does not match. For patterns without Ant wildcards,
     * treat the pattern as a base path: exact match or one or more extra segments (REST path variables).
     */
    private static boolean matchesLiteralBasePath(String apiPattern, String requestUri, String normalizedRequestUri) {
        if (StringUtils.isBlank(apiPattern) || apiPattern.contains(Constants.ASTERISK_SYMBOL) || apiPattern.contains("?")
                || apiPattern.contains("{")) {
            return false;
        }
        return isPathUnderBase(apiPattern, requestUri) || isPathUnderBase(apiPattern, normalizedRequestUri);
    }

    private static boolean isPathUnderBase(String basePattern, String uri) {
        if (StringUtils.isBlank(uri)) {
            return false;
        }
        return uri.equals(basePattern) || uri.startsWith(basePattern + Constants.FORWARD_SLASH);
    }

    /**
     * True for GET requests whose last path segment is exactly "health-check".
     * Supports gateway-prefixed paths (for example /user-service/health-check) without matching
     * paths such as /foo-health-check.
     */
    private static boolean isUnauthenticatedHealthCheckRequest(HttpServletRequest request) {
        if (!HttpMethod.GET.matches(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        int q = uri.indexOf('?');
        if (q >= 0) {
            uri = uri.substring(0, q);
        }
        while (uri.endsWith("/") && uri.length() > 1) {
            uri = uri.substring(0, uri.length() - 1);
        }
        int lastSlash = uri.lastIndexOf('/');
        String lastSegment = lastSlash < 0 ? uri : uri.substring(lastSlash + 1);
        return "health-check".equals(lastSegment);
    }

    private static void proceedWithoutToken(FilterChain filterChain, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSelectedTenantContextHolder.set(Constants.LONG_ZERO);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(null, null, null);
        SecurityContextHolder.getContext().setAuthentication(auth);
        try {
            filterChain.doFilter(request, response);
        } finally {
            InternalAssertionContextHolder.clear();
        }
    }

    /**
     * <p>
     * Used to find open uri to access directly without authorization.
     * </p>
     *
     * @param request {@link HttpServletRequest}
     * @return boolean
     */
    private boolean isOpenUri(HttpServletRequest request) {
        Map<String, List<String>> openUriMap = getOpenUri();
        return Objects.isNull(openUriMap.get(request.getMethod())) ? Boolean.FALSE :
                openUriMap.get(request.getMethod()).stream().anyMatch(uri -> request.getRequestURI().contains(uri));
    }

    /**
     * <p>
     * Used to set authentication in the security context.
     * </p>
     *
     * @param userContexts  {@link ContextsDTO}
     * @param tenantId {@link String}
     */
    private static void setAuthenticationInSecurityContext(ContextsDTO userContexts, String tenantId) {
        UserContextDTO userDto = userContexts.getUserDetail();
        if (Objects.nonNull(userDto.getTimezone())) {
            CustomDateSerializer.USER_ZONE_ID = userDto.getTimezone().getOffset();
        } else {
            CustomDateSerializer.USER_ZONE_ID = Constants.EMPTY;
        }
        UserContextHolder.setUserDto(userDto);
        UserTenantsContextHolder.set(userDto.getOrganizationIds().stream().toList());
        if (null != userDto.getAuthorization()) {
            String username = userDto.getUsername();
            if (username != null) {
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(username, null, null);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        Long selectedTenantId = StringUtils.isNotBlank(tenantId) && tenantId.matches("\\d+") ? Long.parseLong(tenantId) : Constants.LONG_ZERO;
        UserSelectedTenantContextHolder.set(selectedTenantId);
        MDC.put(MdcFilter.USER_ID, String.valueOf(userDto.getId()));
        // Log field only, never used for authorisation: the tenant the request selected, or - when the request names
        // none, as with service-to-service calls - the authenticated user's own tenant, not a misleading 0.
        MDC.put(MdcFilter.TENANT_ID, String.valueOf(selectedTenantId > Constants.LONG_ZERO ? selectedTenantId : userDto.getTenantId()));
    }

    /**
     * <p>
     * This method is used to fetch API permissions from Redis. If the permissions are not present in Redis,
     * it fetches them from the database, stores them in Redis for future use, and then returns them.
     * The permissions are stored in a map where the key is the HTTP method and the value is another map.
     * In the inner map, the key is the API endpoint and the value is a list of roles that have permission to access that endpoint.
     * </p>
     *
     * @return A map containing API permissions. The key is the HTTP method and the value is another map.
     *         In the inner map, the key is the API endpoint and the value is a list of roles that have permission to access that endpoint.
     */
    private Map<String, Map<String, List<String>>> getApiPermission() {
        HashOperations<String, String, Map<String, Map<String, List<String>>>> hashOps = redisApiPermissionTemplate.opsForHash();
        Map<String, Map<String, Map<String, List<String>>>> apiPermission = hashOps.entries(Constants.API_PERMISSION_KEY);
        if (Objects.isNull(apiPermission) || Objects.isNull(apiPermission.get(this.getServiceName()))) {
            Map<String, Map<String, List<String>>> apiPermissionMap = new HashMap<>();
            List<ApiRolePermission> apiRolePermissions = apiRolePermissionRepository.findByServiceNameAndTypeAndIsActiveTrueAndIsDeletedFalse(serviceName, Constants.API_PERMISSION);
            log.debug("API permission cache miss for serviceName: {}, loaded {} entries from database", this.getServiceName(),
                    apiRolePermissions.size());
            apiRolePermissions.stream().forEach(api -> {
                Map<String, List<String>> apiRoleMap = apiPermissionMap.get(api.getMethod()) == null ? new HashMap<>()
                        : apiPermissionMap.get(api.getMethod());
                apiRoleMap.put(api.getApi(), api.getRoles());
                apiPermissionMap.put(api.getMethod(), apiRoleMap);
            });
            hashOps.putAll(Constants.API_PERMISSION_KEY, Map.of(this.getServiceName(), apiPermissionMap));
            redisApiPermissionTemplate.expire(Constants.API_PERMISSION_KEY, Constants.ONE, TimeUnit.HOURS);
            return apiPermissionMap;
        } else {
            return apiPermission.get(this.getServiceName());
        }
    }

    /**
     * <p>
     * This method is used to fetch Open URI from Redis. If the Open URI is not present in Redis,
     * it fetches them from the database, stores them in Redis for future use, and then returns them.
     * The Open URI are stored in a map where the key is the HTTP method and the value is a list of URIs that can be accessed directly without authorization.
     * </p>
     *
     * @return A map containing Open URI. The key is the HTTP method and the value is a list of URIs that can be accessed directly without authorization.
     */
    private Map<String, List<String>> getOpenUri() {
        HashOperations<String, String, Map<String, List<String>>> hashOps = redisOpenUriTemplate.opsForHash();
        Map<String, Map<String, List<String>>> openUri = hashOps.entries(Constants.OPEN_URI_KEY);
        Map<String, List<String>> cachedMap = Objects.nonNull(openUri) ? openUri.get(this.getServiceName()) : null;
        boolean shouldQueryDatabase = Objects.isNull(openUri) || openUri.isEmpty() || Objects.isNull(cachedMap) || cachedMap.isEmpty();

        if (shouldQueryDatabase) {
            Map<String, List<String>> openUriMap = new HashMap<>();
            try {
                List<ApiRolePermission> apiRolePermissions = apiRolePermissionRepository.findByServiceNameAndTypeAndIsActiveTrueAndIsDeletedFalse(serviceName, Constants.OPEN_URI);
                if (apiRolePermissions != null && !apiRolePermissions.isEmpty()) {
                    apiRolePermissions.stream().forEach(api -> {
                        List<String> uriMap = openUriMap.get(api.getMethod()) == null ? new ArrayList<>()
                                : openUriMap.get(api.getMethod());
                        uriMap.add(api.getApi());
                        openUriMap.put(api.getMethod(), uriMap);
                    });
                    log.debug("Open URI cache miss for serviceName: {}, loaded {} method(s) from database",
                            this.getServiceName(), openUriMap.size());
                } else {
                    log.warn("No open URI records found in database for serviceName: {}, type: {}", serviceName, Constants.OPEN_URI);
                }

                hashOps.putAll(Constants.OPEN_URI_KEY, Map.of(this.getServiceName(), openUriMap));
                redisOpenUriTemplate.expire(Constants.OPEN_URI_KEY, Constants.ONE, TimeUnit.HOURS);
            } catch (Exception e) {
                log.error("Error querying database for open URI for serviceName: {}, type: {}", serviceName, Constants.OPEN_URI, e);
            }
            return openUriMap;
        } else {
            return cachedMap;
        }
    }

    /**
     * <p>
     * This method is used to wrap the incoming HttpServletRequest into a ContentCachingRequestWrapper.
     * ContentCachingRequestWrapper is used to cache the content of the request, allowing it to be read multiple times.
     * </p>
     *
     * @param request the original HttpServletRequest that needs to be wrapped
     * @return a ContentCachingRequestWrapper that contains the cached content of the original request. If the original request is already an instance of ContentCachingRequestWrapper, it is returned as is.
     */
    private static ContentCachingRequestWrapper wrapRequest(HttpServletRequest request) {
        if (request instanceof ContentCachingRequestWrapper contentCachingRequestWrapper) {
            return contentCachingRequestWrapper;
        }
        return new ContentCachingRequestWrapper(request, REQUEST_CACHE_LIMIT_BYTES);
    }

    /**
     * <p>
     * This method is used to wrap the incoming HttpServletResponse into a ContentCachingResponseWrapper.
     * ContentCachingResponseWrapper is used to cache the content of the response, allowing it to be read multiple times.
     * </p>
     *
     * @param response the original HttpServletResponse that needs to be wrapped
     * @return a ContentCachingResponseWrapper that contains the cached content of the original response. If the original response is already an instance of ContentCachingResponseWrapper, it is returned as is.
     */
    private static ContentCachingResponseWrapper wrapResponse(HttpServletResponse response) {
        if (response instanceof ContentCachingResponseWrapper contentCachingResponseWrapper) {
            return contentCachingResponseWrapper;
        }
        return new ContentCachingResponseWrapper(response);
    }
}
