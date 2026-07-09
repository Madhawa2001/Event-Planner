package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class AnnouncementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void hostCanCreateAnnouncementAndGuestCanViewInSortedOrder() throws Exception {
        String hostToken = "announcement-host";
        String guestToken = "announcement-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Announcement Event");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(guestToken, inviteCode);

        postJson(
                "/api/events/" + eventId + "/announcements",
                hostToken,
                """
                        {
                          "title": "Normal Update",
                          "message": "Dinner starts at 7 PM.",
                          "priority": "NORMAL"
                        }
                        """,
                201
        );

        JsonNode urgent = postJson(
                "/api/events/" + eventId + "/announcements",
                hostToken,
                """
                        {
                          "title": "Pinned Update",
                          "message": "Main gate has changed.",
                          "priority": "LOW",
                          "pinned": true
                        }
                        """,
                201
        );

        postJson(
                "/api/events/" + eventId + "/announcements",
                hostToken,
                """
                        {
                          "title": "Urgent Update",
                          "message": "Please arrive early.",
                          "priority": "URGENT"
                        }
                        """,
                201
        );

        mockMvc.perform(get("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Pinned Update"))
                .andExpect(jsonPath("$[1].title").value("Urgent Update"))
                .andExpect(jsonPath("$[2].title").value("Normal Update"));

        mockMvc.perform(get("/api/announcements/{announcementId}", urgent.get("id").asText())
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Main gate has changed."));
    }

    @Test
    void guestCannotCreateAnnouncement() throws Exception {
        String hostToken = "announcement-permission-host";
        String guestToken = "announcement-permission-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Announcement Permission Event");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(guestToken, inviteCode);

        mockMvc.perform(post("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Guest-created announcement"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void nonParticipantCannotViewPrivateEventAnnouncement() throws Exception {
        String hostToken = "announcement-private-host";
        String outsiderToken = "announcement-private-outsider";
        syncUser(hostToken);
        syncUser(outsiderToken);

        JsonNode event = createEvent(hostToken, "Private Announcement Event");
        String eventId = event.get("id").asText();
        postJson(
                "/api/events/" + eventId + "/announcements",
                hostToken,
                """
                        {
                          "message": "Private event update"
                        }
                        """,
                201
        );

        mockMvc.perform(get("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(outsiderToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    void disabledAnnouncementsSettingBlocksCreationButExistingAnnouncementsRemainViewable() throws Exception {
        String hostToken = "announcement-settings-host";
        syncUser(hostToken);

        JsonNode event = createEvent(hostToken, "Disabled Announcement Event");
        String eventId = event.get("id").asText();

        postJson(
                "/api/events/" + eventId + "/announcements",
                hostToken,
                """
                        {
                          "message": "Created before disabling"
                        }
                        """,
                201
        );

        mockMvc.perform(put("/api/events/{eventId}/settings", eventId)
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "enableAnnouncements": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enableAnnouncements").value(false));

        mockMvc.perform(post("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "message": "Blocked announcement"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/events/{eventId}/announcements", eventId)
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].message").value("Created before disabling"));
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firebaseUid").value(token));
    }

    private JsonNode createEvent(String token, String title) throws Exception {
        return postJson(
                "/api/events",
                token,
                """
                        {
                          "title": "%s",
                          "type": "PARTY",
                          "startTime": "2026-08-03T12:00:00Z",
                          "visibility": "PRIVATE_INVITE_ONLY"
                        }
                        """.formatted(title),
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
