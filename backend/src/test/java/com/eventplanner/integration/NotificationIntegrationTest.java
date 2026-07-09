package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.eventplanner.notification.DeviceTokenRepository;
import com.eventplanner.notification.NotificationRepository;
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
class NotificationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private DeviceTokenRepository deviceTokenRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void userCanRegisterDeviceTokenAndDuplicateTokenReactivatesSameRecord() throws Exception {
        String userToken = "notification-device-user";
        syncUser(userToken);
        User user = userService.getRequiredUser(userToken);

        JsonNode firstToken = registerDeviceToken(userToken, "ANDROID", "same-device-token");
        JsonNode secondToken = registerDeviceToken(userToken, "IOS", "same-device-token");

        mockMvc.perform(delete("/api/device-tokens/{tokenId}", firstToken.get("id").asText())
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isNoContent());

        JsonNode reactivatedToken = registerDeviceToken(userToken, "WEB", "same-device-token");

        mockMvc.perform(get("/api/notifications/my")
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        org.assertj.core.api.Assertions.assertThat(secondToken.get("id").asText())
                .isEqualTo(firstToken.get("id").asText());
        org.assertj.core.api.Assertions.assertThat(reactivatedToken.get("id").asText())
                .isEqualTo(firstToken.get("id").asText());
        org.assertj.core.api.Assertions.assertThat(deviceTokenRepository.countByUser_IdAndTokenAndActiveTrue(
                user.getId(),
                "same-device-token"
        )).isEqualTo(1);
    }

    @Test
    void hostCanSendEventNotificationAndParticipantsCanListOwnNotifications() throws Exception {
        String hostToken = "notification-send-host";
        String guestToken = "notification-send-guest";
        syncUser(hostToken);
        syncUser(guestToken);
        registerDeviceToken(guestToken, "ANDROID", "guest-push-token");

        JsonNode event = createEvent(hostToken, "Notification Event");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        mockMvc.perform(post("/api/events/{eventId}/notifications", eventId)
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Schedule Changed",
                                  "message": "Dinner moved to 8 PM.",
                                  "notificationType": "ANNOUNCEMENT"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/notifications/my")
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].eventId").value(eventId))
                .andExpect(jsonPath("$[0].title").value("Schedule Changed"))
                .andExpect(jsonPath("$[0].notificationType").value("ANNOUNCEMENT"));

        org.assertj.core.api.Assertions.assertThat(notificationRepository.countByEvent_Id(
                java.util.UUID.fromString(eventId)
        )).isEqualTo(2);
    }

    @Test
    void guestCannotSendEventNotification() throws Exception {
        String hostToken = "notification-forbidden-host";
        String guestToken = "notification-forbidden-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Notification Forbidden Event");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        mockMvc.perform(post("/api/events/{eventId}/notifications", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Guest Notice",
                                  "message": "Guests cannot send this.",
                                  "notificationType": "GENERAL"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotReadAnotherUsersNotification() throws Exception {
        String hostToken = "notification-read-host";
        String guestToken = "notification-read-guest";
        String outsiderToken = "notification-read-outsider";
        syncUser(hostToken);
        syncUser(guestToken);
        syncUser(outsiderToken);

        JsonNode event = createEvent(hostToken, "Notification Read Event");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        sendEventNotification(hostToken, eventId);

        String guestNotificationId = listMyNotifications(guestToken).get(0).get("id").asText();

        mockMvc.perform(post("/api/notifications/{notificationId}/read", guestNotificationId)
                        .header("Authorization", bearer(outsiderToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/notifications/{notificationId}/read", guestNotificationId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.readAt").exists());
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firebaseUid").value(token));
    }

    private JsonNode registerDeviceToken(String token, String platform, String deviceToken) throws Exception {
        return postJson(
                "/api/device-tokens",
                token,
                """
                        {
                          "platform": "%s",
                          "token": "%s"
                        }
                        """.formatted(platform, deviceToken),
                201
        );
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

    private JsonNode sendEventNotification(String token, String eventId) throws Exception {
        return postJson(
                "/api/events/" + eventId + "/notifications",
                token,
                """
                        {
                          "title": "Event Update",
                          "message": "A new update is available.",
                          "notificationType": "GENERAL"
                        }
                        """,
                201
        );
    }

    private JsonNode listMyNotifications(String token) throws Exception {
        String response = mockMvc.perform(get("/api/notifications/my")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return objectMapper.readTree(response);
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
