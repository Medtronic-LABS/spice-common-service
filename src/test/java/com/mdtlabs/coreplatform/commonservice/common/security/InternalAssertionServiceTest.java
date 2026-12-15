package com.mdtlabs.coreplatform.commonservice.common.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.ECPrivateKey;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResyncDetailsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

class InternalAssertionServiceTest {

    private InternalAssertionService internalAssertionService;
    private InternalAssertionService verifyOnlyService;
    private ECPrivateKey privateKey;
    private ECPublicKey publicKey;
    private ECPrivateKey otherPrivateKey;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair keyPair = generator.generateKeyPair();
        privateKey = (ECPrivateKey) keyPair.getPrivate();
        publicKey = (ECPublicKey) keyPair.getPublic();

        KeyPair otherKeyPair = generator.generateKeyPair();
        otherPrivateKey = (ECPrivateKey) otherKeyPair.getPrivate();

        internalAssertionService = new InternalAssertionService();
        ReflectionTestUtils.setField(internalAssertionService, "privateKeyBase64",
                Base64.getEncoder().encodeToString(privateKey.getEncoded()));
        ReflectionTestUtils.setField(internalAssertionService, "publicKeyBase64",
                Base64.getEncoder().encodeToString(publicKey.getEncoded()));
        ReflectionTestUtils.invokeMethod(internalAssertionService, "init");

        // Mirrors a downstream (non-auth) service: only the public key is configured.
        verifyOnlyService = new InternalAssertionService();
        ReflectionTestUtils.setField(verifyOnlyService, "publicKeyBase64",
                Base64.getEncoder().encodeToString(publicKey.getEncoded()));
        ReflectionTestUtils.invokeMethod(verifyOnlyService, "init");
    }

    private UserContextDTO buildFullUserContext() {
        UserContextDTO userContextDTO = new UserContextDTO();
        userContextDTO.setId(42L);
        userContextDTO.setFirstName("Jane");
        userContextDTO.setLastName("Doe");
        userContextDTO.setUsername("jane.doe");
        userContextDTO.setEmail("jane.doe@example.com");
        userContextDTO.setPhoneNumber("+1234567890");
        Role role = new Role();
        role.setId(7L);
        role.setName("ROLE_ADMIN");
        userContextDTO.setRoles(List.of(role));
        userContextDTO.setActive(true);
        userContextDTO.setAuthorization("Bearer original-token");
        userContextDTO.setCookie("cookie-value");
        userContextDTO.setCurrentDate(123456789L);
        userContextDTO.setTenantId(99L);
        userContextDTO.setCountryCode("US");
        Country country = new Country();
        country.setId(1L);
        userContextDTO.setCountry(country);
        userContextDTO.setIsSuperUser(false);
        userContextDTO.setIsJobUser(false);
        Set<Long> organizationIds = new HashSet<>();
        organizationIds.add(11L);
        organizationIds.add(12L);
        userContextDTO.setOrganizationIds(organizationIds);
        Set<String> suiteAccess = new HashSet<>();
        suiteAccess.add("SPICE");
        userContextDTO.setSuiteAccess(suiteAccess);
        userContextDTO.setClient("mob");
        userContextDTO.setFhirId("fhir-123");
        userContextDTO.setDistrictCode("D1");
        Timezone timezone = new Timezone();
        timezone.setId(1L);
        timezone.setOffset("+05:30");
        userContextDTO.setTimezone(timezone);
        userContextDTO.setCultureId(3L);
        userContextDTO.setIsTermsAndConditionsAccepted(true);
        return userContextDTO;
    }

    @Test
    void mintThrowsWhenPrivateKeyNotConfigured() {
        UserContextDTO userContextDTO = buildFullUserContext();
        assertThrows(IllegalStateException.class, () -> verifyOnlyService.mint(userContextDTO));
    }

    @Test
    void verifyReturnsEmptyWhenPublicKeyNotConfigured() throws Exception {
        InternalAssertionService noKeyService = new InternalAssertionService();
        ReflectionTestUtils.invokeMethod(noKeyService, "init");
        String assertion = internalAssertionService.mint(buildFullUserContext());
        assertTrue(noKeyService.verify(assertion).isEmpty());
    }

    @Test
    void verifyRoundTripsEveryFieldOfTheOriginalUserContext() {
        UserContextDTO original = buildFullUserContext();
        String assertion = internalAssertionService.mint(original);

        Optional<UserContextDTO> result = verifyOnlyService.verify(assertion);

        assertTrue(result.isPresent());
        UserContextDTO reconstructed = result.get();
        assertEquals(original.getId(), reconstructed.getId());
        assertEquals(original.getFirstName(), reconstructed.getFirstName());
        assertEquals(original.getLastName(), reconstructed.getLastName());
        assertEquals(original.getUsername(), reconstructed.getUsername());
        assertEquals(original.getEmail(), reconstructed.getEmail());
        assertEquals(original.getPhoneNumber(), reconstructed.getPhoneNumber());
        assertEquals(original.getRoles().size(), reconstructed.getRoles().size());
        assertEquals(original.getRoles().get(0).getName(), reconstructed.getRoles().get(0).getName());
        assertEquals(original.isActive(), reconstructed.isActive());
        assertEquals(original.getAuthorization(), reconstructed.getAuthorization());
        assertEquals(original.getCookie(), reconstructed.getCookie());
        assertEquals(original.getCurrentDate(), reconstructed.getCurrentDate());
        assertEquals(original.getTenantId(), reconstructed.getTenantId());
        assertEquals(original.getCountryCode(), reconstructed.getCountryCode());
        assertEquals(original.getCountry().getId(), reconstructed.getCountry().getId());
        assertEquals(original.getIsSuperUser(), reconstructed.getIsSuperUser());
        assertEquals(original.getIsJobUser(), reconstructed.getIsJobUser());
        assertEquals(original.getOrganizationIds(), reconstructed.getOrganizationIds());
        assertEquals(original.getSuiteAccess(), reconstructed.getSuiteAccess());
        assertEquals(original.getClient(), reconstructed.getClient());
        assertEquals(original.getFhirId(), reconstructed.getFhirId());
        assertEquals(original.getDistrictCode(), reconstructed.getDistrictCode());
        assertEquals(original.getTimezone().getOffset(), reconstructed.getTimezone().getOffset());
        assertEquals(original.getCultureId(), reconstructed.getCultureId());
        assertEquals(original.getIsTermsAndConditionsAccepted(), reconstructed.getIsTermsAndConditionsAccepted());
    }

    @Test
    void verifyRoundTripsNestedResyncDetails() {
        UserContextDTO original = buildFullUserContext();
        ResyncDetailsDTO resyncDetails = new ResyncDetailsDTO();
        resyncDetails.setToken("1f0c8a2e-0000-4000-8000-000000000001");
        resyncDetails.setScope("MEMBERS");
        resyncDetails.setFrozen(true);
        original.setResyncDetails(resyncDetails);

        Optional<UserContextDTO> result = verifyOnlyService.verify(internalAssertionService.mint(original));

        assertTrue(result.isPresent());
        assertEquals(resyncDetails, result.get().getResyncDetails());
    }

    @Test
    void verifyKeepsResyncDetailsNullWhenAbsent() {
        Optional<UserContextDTO> result = verifyOnlyService.verify(internalAssertionService.mint(buildFullUserContext()));

        assertTrue(result.isPresent());
        assertNull(result.get().getResyncDetails());
    }

    @Test
    @SuppressWarnings("unchecked")
    void verifyIgnoresFieldsAddedByANewerBuild() throws Exception {
        // UHIS-3588 (review P2-2): an assertion minted by a newer build can carry fields this build
        // doesn't know (top-level or on a role); it must still verify instead of being dropped.
        java.util.Map<String, Object> userData = new com.fasterxml.jackson.databind.ObjectMapper()
                .convertValue(buildFullUserContext(), java.util.Map.class);
        userData.put("someFutureField", "x");
        java.util.Map<String, Object> role = new java.util.HashMap<>(
                ((List<java.util.Map<String, Object>>) userData.get("roles")).get(0));
        role.put("someFutureRoleFlag", true);
        userData.put("roles", List.of(role));
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(Constants.TOKEN_ISSUER)
                .subject(Constants.INTERNAL_ASSERTION_SUBJECT)
                .claim(Constants.USER_DATA, userData)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(60)))
                .build();
        SignedJWT signedJwt = new SignedJWT(new JWSHeader(JWSAlgorithm.ES256), claims);
        signedJwt.sign(new ECDSASigner(privateKey));

        Optional<UserContextDTO> verified = verifyOnlyService.verify(signedJwt.serialize());

        assertTrue(verified.isPresent());
        assertEquals("jane.doe", verified.get().getUsername());
        assertEquals("ROLE_ADMIN", verified.get().getRoles().get(0).getName());
    }

    @Test
    void verifyRejectsExpiredAssertion() throws Exception {
        Instant issuedInThePast = Instant.now().minusSeconds(120);
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(Constants.TOKEN_ISSUER)
                .subject(Constants.INTERNAL_ASSERTION_SUBJECT)
                .claim(Constants.USER_DATA, new com.fasterxml.jackson.databind.ObjectMapper()
                        .convertValue(buildFullUserContext(), Object.class))
                .issueTime(Date.from(issuedInThePast))
                .expirationTime(Date.from(issuedInThePast.plusSeconds(60)))
                .build();
        SignedJWT signedJwt = new SignedJWT(new JWSHeader(JWSAlgorithm.ES256), claims);
        signedJwt.sign(new ECDSASigner(privateKey));

        assertTrue(verifyOnlyService.verify(signedJwt.serialize()).isEmpty());
    }

    @Test
    void verifyRejectsTamperedSignature() {
        String assertion = internalAssertionService.mint(buildFullUserContext());
        String tampered = assertion.substring(0, assertion.length() - 4) + "abcd";

        assertTrue(verifyOnlyService.verify(tampered).isEmpty());
    }

    @Test
    void verifyRejectsAssertionSignedByAnUntrustedKey() throws Exception {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(Constants.TOKEN_ISSUER)
                .subject(Constants.INTERNAL_ASSERTION_SUBJECT)
                .claim(Constants.USER_DATA, new com.fasterxml.jackson.databind.ObjectMapper()
                        .convertValue(buildFullUserContext(), Object.class))
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(60)))
                .build();
        SignedJWT signedJwt = new SignedJWT(new JWSHeader(JWSAlgorithm.ES256), claims);
        signedJwt.sign(new ECDSASigner(otherPrivateKey));

        assertTrue(verifyOnlyService.verify(signedJwt.serialize()).isEmpty());
    }

    @Test
    void verifyRejectsBlankOrMalformedAssertion() {
        assertFalse(verifyOnlyService.verify(null).isPresent());
        assertFalse(verifyOnlyService.verify("").isPresent());
        assertFalse(verifyOnlyService.verify("not-a-jwt").isPresent());
    }
}
