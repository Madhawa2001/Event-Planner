package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
class MediaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void participantCanRequestUploadUrlAndCompleteUploadThenViewActiveMedia() throws Exception {
        String hostToken = "media-host";
        String guestToken = "media-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Media Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        JsonNode upload = requestUploadUrl(guestToken, eventId, "dance-floor.jpg", "image/jpeg");

        mockMvc.perform(post("/api/events/{eventId}/media/complete", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "mediaId": "%s",
                                  "url": "https://local.test/dance-floor.jpg",
                                  "thumbnailUrl": "https://local.test/thumbs/dance-floor.jpg",
                                  "caption": "Dance floor"
                                }
                                """.formatted(upload.get("mediaId").asText())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.mediaType").value("IMAGE"))
                .andExpect(jsonPath("$.caption").value("Dance floor"));

        mockMvc.perform(get("/api/events/{eventId}/media", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(upload.get("mediaId").asText()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        mockMvc.perform(get("/api/media/{mediaId}", upload.get("mediaId").asText())
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://local.test/dance-floor.jpg"));
    }

    @Test
    void guestUploadBlockedWhenGuestUploadsDisabled() throws Exception {
        String hostToken = "media-upload-setting-host";
        String guestToken = "media-upload-setting-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Media Guest Upload Disabled Event", "CONFERENCE");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        mockMvc.perform(post("/api/events/{eventId}/media/upload-url", eventId)
                        .header("Authorization", bearer(guestToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadRequestBody("guest-photo.jpg", "image/jpeg")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/events/{eventId}/media/upload-url", eventId)
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadRequestBody("host-photo.jpg", "image/jpeg")))
                .andExpect(status().isCreated());
    }

    @Test
    void uploadBlockedWhenPhotoGalleryDisabled() throws Exception {
        String hostToken = "media-gallery-host";
        syncUser(hostToken);

        JsonNode event = createEvent(hostToken, "Media Gallery Disabled Event", "PARTY");
        String eventId = event.get("id").asText();
        updateSettings(hostToken, eventId, """
                {
                  "enablePhotoGallery": false
                }
                """);

        mockMvc.perform(post("/api/events/{eventId}/media/upload-url", eventId)
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadRequestBody("host-photo.jpg", "image/jpeg")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void uploaderCanDeleteOwnMedia() throws Exception {
        String hostToken = "media-delete-owner-host";
        String guestToken = "media-delete-owner-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Media Owner Delete Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        JsonNode media = createActiveMedia(guestToken, eventId, "owner-photo.jpg");

        mockMvc.perform(delete("/api/media/{mediaId}", media.get("mediaId").asText())
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/events/{eventId}/media", eventId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void guestCannotDeleteSomeoneElsesMediaButHostCanDeleteAnyMedia() throws Exception {
        String hostToken = "media-delete-any-host";
        String guestOneToken = "media-delete-any-guest-one";
        String guestTwoToken = "media-delete-any-guest-two";
        syncUser(hostToken);
        syncUser(guestOneToken);
        syncUser(guestTwoToken);

        JsonNode event = createEvent(hostToken, "Media Delete Any Event", "PARTY");
        String eventId = event.get("id").asText();
        String inviteCode = createInvitation(hostToken, eventId);
        joinEvent(guestOneToken, inviteCode);
        joinEvent(guestTwoToken, inviteCode);
        JsonNode media = createActiveMedia(guestOneToken, eventId, "guest-one-photo.jpg");

        mockMvc.perform(delete("/api/media/{mediaId}", media.get("mediaId").asText())
                        .header("Authorization", bearer(guestTwoToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/media/{mediaId}", media.get("mediaId").asText())
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isNoContent());
    }

    @Test
    void unsupportedContentTypeIsRejected() throws Exception {
        String hostToken = "media-invalid-host";
        syncUser(hostToken);

        JsonNode event = createEvent(hostToken, "Media Invalid Event", "PARTY");

        mockMvc.perform(post("/api/events/{eventId}/media/upload-url", event.get("id").asText())
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(uploadRequestBody("notes.pdf", "application/pdf")))
                .andExpect(status().isBadRequest());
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

    private JsonNode requestUploadUrl(String token, String eventId, String filename, String contentType) throws Exception {
        return postJson(
                "/api/events/" + eventId + "/media/upload-url",
                token,
                uploadRequestBody(filename, contentType),
                201
        );
    }

    private JsonNode createActiveMedia(String token, String eventId, String filename) throws Exception {
        JsonNode upload = requestUploadUrl(token, eventId, filename, "image/jpeg");
        postJson(
                "/api/events/" + eventId + "/media/complete",
                token,
                """
                        {
                          "mediaId": "%s",
                          "url": "https://local.test/%s"
                        }
                        """.formatted(upload.get("mediaId").asText(), filename),
                200
        );
        return upload;
    }

    private void updateSettings(String token, String eventId, String body) throws Exception {
        mockMvc.perform(put("/api/events/{eventId}/settings", eventId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    private String uploadRequestBody(String filename, String contentType) {
        return """
                {
                  "originalFilename": "%s",
                  "contentType": "%s",
                  "fileSizeBytes": 12345,
                  "caption": "A photo"
                }
                """.formatted(filename, contentType);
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
