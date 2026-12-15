package com.mdtlabs.coreplatform.commonservice.common.model.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * <p>
 * Regression test for a ModelMapper pitfall found in code review: {@code User.isActive} is a
 * primitive {@code boolean}, and ModelMapper writes a null {@code Boolean} source through as
 * {@code false} rather than leaving the destination at its own default. A request that omits
 * {@code isActive} must still map to an active user - this is exactly what silently deactivated
 * users created via {@code UserServiceImpl.createSuperAdmin} and
 * {@code OrganizationServiceImpl.updateSuperAdmin}, both of which map straight through
 * ModelMapper without the null-safe check {@code OrganizationServiceImpl.mapUser} otherwise
 * applies.
 * </p>
 *
 * <p>
 * UHIS-3774: also checks that an absent {@code programOrganizerId} stays distinguishable from an
 * explicit {@code null} through deserialization and re-serialization (the admin-service Feign hop).
 * </p>
 */
class UserRequestDTOTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** Mirrors admin-service's {@code HealthFacilityUserAddRequestDTO}, which unwraps the user fields. */
    @Data
    static class UnwrappedUserRequest {
        private Long healthFacilityId;

        @JsonUnwrapped
        private UserRequestDTO user;
    }

    @Test
    void isActiveDefaultsToTrueSoOmittingItDoesNotMapToAnInactiveUser() {
        UserRequestDTO request = new UserRequestDTO();

        User mapped = new ModelMapper().map(request, User.class);

        assertTrue(mapped.isActive());
    }

    @Test
    void absentProgramOrganizerIdIsNotProvidedAndStaysAbsentWhenForwarded() throws Exception {
        UserRequestDTO request = objectMapper.readValue("{\"firstName\":\"Rina\"}", UserRequestDTO.class);

        assertFalse(request.isProgramOrganizerIdProvided());
        assertNull(request.getProgramOrganizerId());
        JsonNode forwarded = objectMapper.valueToTree(request);
        assertFalse(forwarded.has("programOrganizerId"));
        assertFalse(forwarded.has("programOrganizerIdProvided"));
        assertFalse(objectMapper.treeToValue(forwarded, UserRequestDTO.class).isProgramOrganizerIdProvided());
    }

    @Test
    void explicitNullProgramOrganizerIdIsProvidedAndForwardedAsNull() throws Exception {
        UserRequestDTO request = objectMapper.readValue("{\"programOrganizerId\":null}", UserRequestDTO.class);

        assertTrue(request.isProgramOrganizerIdProvided());
        assertNull(request.getProgramOrganizerId());
        JsonNode forwarded = objectMapper.valueToTree(request);
        assertTrue(forwarded.has("programOrganizerId"));
        assertTrue(forwarded.get("programOrganizerId").isNull());
        assertTrue(objectMapper.treeToValue(forwarded, UserRequestDTO.class).isProgramOrganizerIdProvided());
    }

    @Test
    void programOrganizerIdValueRoundTripsAndAcceptsTheSnakeCaseAlias() throws Exception {
        UserRequestDTO request = objectMapper.readValue("{\"program_organizer_id\":7}", UserRequestDTO.class);

        assertTrue(request.isProgramOrganizerIdProvided());
        assertEquals(7L, request.getProgramOrganizerId());
        UserRequestDTO forwarded = objectMapper.readValue(objectMapper.writeValueAsString(request),
                UserRequestDTO.class);
        assertTrue(forwarded.isProgramOrganizerIdProvided());
        assertEquals(7L, forwarded.getProgramOrganizerId());
    }

    @Test
    void presenceSurvivesAnUnwrappedWrapper() throws Exception {
        UnwrappedUserRequest absent = objectMapper.readValue("{\"healthFacilityId\":1,\"firstName\":\"Rina\"}",
                UnwrappedUserRequest.class);
        UnwrappedUserRequest cleared = objectMapper.readValue("{\"healthFacilityId\":1,\"programOrganizerId\":null}",
                UnwrappedUserRequest.class);

        assertFalse(absent.getUser().isProgramOrganizerIdProvided());
        assertTrue(cleared.getUser().isProgramOrganizerIdProvided());
        assertNull(cleared.getUser().getProgramOrganizerId());
    }

    @Test
    void settingProgramOrganizerIdInCodeMarksItProvided() {
        UserRequestDTO request = new UserRequestDTO();
        request.setProgramOrganizerId(null);

        assertTrue(request.isProgramOrganizerIdProvided());
    }

    @Test
    void modelMapperCopyKeepsANonNullProgramOrganizerId() {
        UserRequestDTO source = new UserRequestDTO();
        source.setProgramOrganizerId(7L);

        UserRequestDTO copy = new ModelMapper().map(source, UserRequestDTO.class);

        assertTrue(copy.isProgramOrganizerIdProvided());
        assertEquals(7L, copy.getProgramOrganizerId());
    }
}
