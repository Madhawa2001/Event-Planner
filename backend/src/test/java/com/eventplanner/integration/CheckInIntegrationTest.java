package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventplanner.user.User;
import com.eventplanner.user.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CheckInIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Test
    void participantCanSelfCheckIn() throws Exception {
        String hostToken = "checkin-self-host";
        String guestToken = "checkin-self-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Self Check-in Event", "CORPORATE");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        User guest = userService.getRequiredUser(guestToken);

        mockMvc.perform(post("/api/events/{eventId}/check-in", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "note": "At main entrance"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(guest.getId().toString()))
                .andExpect(jsonPath("$.checkedInBy").value(guest.getId().toString()))
                .andExpect(jsonPath("$.method").value("SELF"));

        mockMvc.perform(get("/api/events/{eventId}/check-ins/me", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value("At main entrance"));
    }

    @Test
    void hostCanCheckInGuest() throws Exception {
        String hostToken = "checkin-host-host";
        String guestToken = "checkin-host-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Host Check-in Event", "CORPORATE");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        User host = userService.getRequiredUser(hostToken);
        User guest = userService.getRequiredUser(guestToken);

        mockMvc.perform(post("/api/events/{eventId}/check-ins/{userId}", eventId, guest.getId())
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "note": "Checked by front desk"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(guest.getId().toString()))
                .andExpect(jsonPath("$.checkedInBy").value(host.getId().toString()))
                .andExpect(jsonPath("$.method").value("HOST"));
    }

    @Test
    void guestCannotCheckInAnotherGuest() throws Exception {
        String hostToken = "checkin-other-host";
        String guestOneToken = "checkin-other-guest-one";
        String guestTwoToken = "checkin-other-guest-two";
        syncUser(hostToken);
        syncUser(guestOneToken);
        syncUser(guestTwoToken);

        JsonNode event = createEvent(hostToken, "Guest Other Check-in Event", "CORPORATE");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(guestOneToken, inviteCode);
        joinEvent(guestTwoToken, inviteCode);
        User guestTwo = userService.getRequiredUser(guestTwoToken);

        mockMvc.perform(post("/api/events/{eventId}/check-ins/{userId}", eventId, guestTwo.getId())
                        .header("Authorization", bearer(guestOneToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void checkInDisabledBlocksCheckIn() throws Exception {
        String hostToken = "checkin-disabled-host";
        String guestToken = "checkin-disabled-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Disabled Check-in Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        mockMvc.perform(post("/api/events/{eventId}/check-in", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateCheckInReturnsExistingRecord() throws Exception {
        String hostToken = "checkin-duplicate-host";
        String guestToken = "checkin-duplicate-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Duplicate Check-in Event", "CORPORATE");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        JsonNode firstCheckIn = postJson(
                "/api/events/" + eventId + "/check-in",
                guestToken,
                """
                        {
                          "note": "First scan"
                        }
                        """,
                200
        );
        JsonNode secondCheckIn = postJson(
                "/api/events/" + eventId + "/check-in",
                guestToken,
                """
                        {
                          "note": "Second scan"
                        }
                        """,
                200
        );

        org.assertj.core.api.Assertions.assertThat(secondCheckIn.get("id").asText())
                .isEqualTo(firstCheckIn.get("id").asText());
        org.assertj.core.api.Assertions.assertThat(secondCheckIn.get("note").asText())
                .isEqualTo("First scan");
    }

    @Test
    void hostCanViewSummaryAndGuestCannotViewSummary() throws Exception {
        String hostToken = "checkin-summary-host";
        String guestToken = "checkin-summary-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Check-in Summary Event", "CORPORATE");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        postJson("/api/events/" + eventId + "/check-in", guestToken, "{}", 200);

        mockMvc.perform(get("/api/events/{eventId}/check-ins/summary", eventId)
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalParticipants").value(2))
                .andExpect(jsonPath("$.checkedInCount").value(1))
                .andExpect(jsonPath("$.notCheckedInCount").value(1));

        mockMvc.perform(get("/api/events/{eventId}/check-ins/summary", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/events/{eventId}/check-ins", eventId)
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firebaseUid").value(token));
    }

    private JsonNode createEvent(String token, String title, String type) throws Exception {
        return postJson(
                "/api/events",
                token,
                """
                        {
                          "title": "%s",
                          "type": "%s",
                          "startTime": "2026-08-03T12:00:00Z",
                          "visibility": "PRIVATE_INVITE_ONLY"
                        }
                        """.formatted(title, type),
                201
        );
    }

    private String createInvitation(String token, String eventId) throws Exception {
        JsonNode invitation = postJson(
                "/api/events/" + eventId + "/invitations",
                token,
                """
                        {
                          "inviteType": "GENERAL",
                          "maxUses": 10
                        }
                        """,
                201
        );
        return invitation.get("inviteCode").asText();
    }

    private void joinEvent(String token, String inviteCode) throws Exception {
        mockMvc.perform(post("/api/invitations/{inviteCode}/join", inviteCode)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
    }

    private JsonNode postJson(String path, String token, String body, int expectedStatus) throws Exception {
        String response = mockMvc.perform(post(path)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
