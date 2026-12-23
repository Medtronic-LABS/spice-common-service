package com.mdtlabs.coreplatform.commonservice.common.security;

import java.security.KeyFactory;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.text.ParseException;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jose.crypto.ECDSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import jakarta.annotation.PostConstruct;

/**
 * <p>
 * Mints and verifies the {@code X-Internal-Assertion} - a short-lived, ES256-signed JWT standing in
 * for a caller's already-validated {@link UserContextDTO}, so a downstream service can skip
 * re-validating with auth-service on the next hop. Only auth-service is configured with the private
 * key (it is the sole minter); every other service is configured with only the public key (verify
 * only). Forwarded downstream by each service's {@code FeignConfig}/{@code RestTemplateConfig} and
 * consumed by {@code AuthenticationFilter}'s fast verify-only path.
 * </p>
 */
@Component
public class InternalAssertionService {

    private static final long TTL_SECONDS = 60;
    private static final long CLOCK_SKEW_SECONDS = 5;

    @Value("${app.internal-assertion-private-key:}")
    private String privateKeyBase64;

    @Value("${app.internal-assertion-public-key:}")
    private String publicKeyBase64;

    private ECPrivateKey privateKey;
    private ECPublicKey publicKey;

    @PostConstruct
    private void init() {
        if (StringUtils.isNotBlank(privateKeyBase64)) {
            try {
                privateKey = loadPrivateKey(privateKeyBase64);
            } catch (Exception exception) {
                Logger.logError("Failed to load internal assertion private key", exception);
            }
        }
        if (StringUtils.isNotBlank(publicKeyBase64)) {
            try {
                publicKey = loadPublicKey(publicKeyBase64);
            } catch (Exception exception) {
                Logger.logError("Failed to load internal assertion public key", exception);
            }
        }
    }

    /**
     * <p>
     * Signs a short-lived assertion carrying every field of {@code userContextDTO}, so that
     * {@link #verify(String)} can reconstruct a {@link UserContextDTO} behaviorally equivalent to
     * the one auth-service's {@code /authenticate} would have produced for the same user - not a
     * stripped-down, roles-only stand-in.
     * </p>
     *
     * @param userContextDTO the already-validated user context to stand in for
     * @return the serialized, signed assertion
     * @throws IllegalStateException if this service has no private key configured (i.e. this is not
     *                                auth-service), or signing otherwise fails
     */
    public String mint(UserContextDTO userContextDTO) {
        if (Objects.isNull(privateKey)) {
            throw new IllegalStateException("Internal assertion private key is not configured");
        }
        try {
            Map<String, Object> userData = new ObjectMapper().convertValue(userContextDTO, Map.class);
            Instant now = Instant.now();
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .issuer(Constants.TOKEN_ISSUER)
                    .subject(Constants.INTERNAL_ASSERTION_SUBJECT)
                    .claim(Constants.USER_DATA, userData)
                    .issueTime(Date.from(now))
                    .expirationTime(Date.from(now.plusSeconds(TTL_SECONDS)))
                    .jwtID(UUID.randomUUID().toString())
                    .build();
            SignedJWT signedJwt = new SignedJWT(new JWSHeader(JWSAlgorithm.ES256), claims);
            signedJwt.sign(new ECDSASigner(privateKey));
            return signedJwt.serialize();
        } catch (JOSEException exception) {
            throw new IllegalStateException("Failed to mint internal assertion", exception);
        }
    }

    /**
     * <p>
     * Verifies the ES256 signature, expiry (~60s TTL) and clock-skew allowance (~5s) of
     * {@code assertion}, then reconstructs the full {@link UserContextDTO} it carries.
     * </p>
     *
     * @param assertion the raw {@code X-Internal-Assertion} header value
     * @return the reconstructed user context, or {@link Optional#empty()} if the assertion is
     *         missing, malformed, tampered, expired, or this service has no public key configured
     */
    public Optional<UserContextDTO> verify(String assertion) {
        if (Objects.isNull(publicKey) || StringUtils.isBlank(assertion)) {
            return Optional.empty();
        }
        try {
            SignedJWT signedJwt = SignedJWT.parse(assertion);
            if (!signedJwt.verify(new ECDSAVerifier(publicKey))) {
                return Optional.empty();
            }
            JWTClaimsSet claims = signedJwt.getJWTClaimsSet();
            if (!isWithinValidityWindow(claims)) {
                return Optional.empty();
            }
            Object rawUserData = claims.getClaim(Constants.USER_DATA);
            // UHIS-3588 (review P2-2): ignore fields this build doesn't know, so a token or assertion
            // issued by a newer build (e.g. one that added a role flag) still parses after a rollback
            // or while two versions run side by side.
            UserContextDTO userContextDTO = JsonMapper.builder()
                    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build()
                    .convertValue(rawUserData, UserContextDTO.class);
            return Optional.of(userContextDTO);
        } catch (ParseException | JOSEException | IllegalArgumentException | JacksonException _) {
            return Optional.empty();
        }
    }

    private boolean isWithinValidityWindow(JWTClaimsSet claims) {
        Instant now = Instant.now();
        Date expirationTime = claims.getExpirationTime();
        if (Objects.isNull(expirationTime) || now.isAfter(expirationTime.toInstant().plusSeconds(CLOCK_SKEW_SECONDS))) {
            return false;
        }
        Date issueTime = claims.getIssueTime();
        return Objects.isNull(issueTime) || !now.isBefore(issueTime.toInstant().minusSeconds(CLOCK_SKEW_SECONDS));
    }

    private static ECPrivateKey loadPrivateKey(String base64Der) throws Exception {
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64Der));
        KeyFactory keyFactory = KeyFactory.getInstance("EC");
        return (ECPrivateKey) keyFactory.generatePrivate(keySpec);
    }

    private static ECPublicKey loadPublicKey(String base64Der) throws Exception {
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(base64Der));
        KeyFactory keyFactory = KeyFactory.getInstance("EC");
        return (ECPublicKey) keyFactory.generatePublic(keySpec);
    }
}
