package com.eventplanner.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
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
class PollIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void hostCanCreatePollAndGuestCannotCreatePoll() throws Exception {
        String hostToken = "poll-create-host";
        String guestToken = "poll-create-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Poll Create Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));

        mockMvc.perform(post("/api/events/{eventId}/polls", eventId)
                        .header("Authorization", bearer(hostToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pollBody("Best activity?", "OPEN", false)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.question").value("Best activity?"))
                .andExpect(jsonPath("$.options.length()").value(2));

        createPoll(guestToken, eventId, "Guest poll?", "OPEN", false, 403);
    }

    @Test
    void pollsDisabledBlocksCreation() throws Exception {
        String hostToken = "poll-disabled-host";
        syncUser(hostToken);

        JsonNode event = createEvent(hostToken, "Poll Disabled Event", "WEDDING");

        createPoll(hostToken, event.get("id").asText(), "Disabled?", "OPEN", false, 400);
    }

    @Test
    void participantCanVoteAndNonParticipantCannotVote() throws Exception {
        String hostToken = "poll-vote-host";
        String guestToken = "poll-vote-guest";
        String outsiderToken = "poll-vote-outsider";
        syncUser(hostToken);
        syncUser(guestToken);
        syncUser(outsiderToken);

        JsonNode event = createEvent(hostToken, "Poll Vote Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        JsonNode poll = createPoll(hostToken, eventId, "Choose a snack", "OPEN", false, 201);
        String pollId = poll.get("id").asText();
        String optionId = poll.get("options").get(0).get("id").asText();

        vote(guestToken, pollId, optionId, 200);
        vote(outsiderToken, pollId, optionId, 403);
    }

    @Test
    void singleChoiceVoteReplacesPreviousVoteAndResultsAreCorrect() throws Exception {
        String hostToken = "poll-single-host";
        String guestToken = "poll-single-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Poll Single Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        JsonNode poll = createPoll(hostToken, eventId, "Pick one", "OPEN", false, 201);
        String pollId = poll.get("id").asText();
        String firstOptionId = poll.get("options").get(0).get("id").asText();
        String secondOptionId = poll.get("options").get(1).get("id").asText();

        vote(guestToken, pollId, firstOptionId, 200);
        vote(guestToken, pollId, secondOptionId, 200);

        mockMvc.perform(get("/api/polls/{pollId}/results", pollId)
                        .header("Authorization", bearer(hostToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVotes").value(1))
                .andExpect(jsonPath("$.options[0].voteCount").value(0))
                .andExpect(jsonPath("$.options[1].voteCount").value(1))
                .andExpect(jsonPath("$.options[1].percentage").value(100.0));
    }

    @Test
    void multipleChoicePollAllowsMultipleVotes() throws Exception {
        String hostToken = "poll-multiple-host";
        String guestToken = "poll-multiple-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Poll Multiple Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        JsonNode poll = createPoll(hostToken, eventId, "Pick many", "OPEN", true, 201);
        String pollId = poll.get("id").asText();
        String firstOptionId = poll.get("options").get(0).get("id").asText();
        String secondOptionId = poll.get("options").get(1).get("id").asText();

        vote(guestToken, pollId, firstOptionId + "\", \"" + secondOptionId, 200);

        mockMvc.perform(get("/api/polls/{pollId}/results", pollId)
                        .header("Authorization", bearer(guestToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVotes").value(2))
                .andExpect(jsonPath("$.options[0].voteCount").value(1))
                .andExpect(jsonPath("$.options[1].voteCount").value(1));
    }

    @Test
    void closedPollBlocksVoting() throws Exception {
        String hostToken = "poll-closed-host";
        String guestToken = "poll-closed-guest";
        syncUser(hostToken);
        syncUser(guestToken);

        JsonNode event = createEvent(hostToken, "Poll Closed Event", "PARTY");
        String eventId = event.get("id").asText();
        joinEvent(guestToken, createInvitation(hostToken, eventId));
        JsonNode poll = createPoll(hostToken, eventId, "Closed?", "CLOSED", false, 201);
        String optionId = poll.get("options").get(0).get("id").asText();

        vote(guestToken, poll.get("id").asText(), optionId, 400);
    }

    private void syncUser(String token) throws Exception {
        mockMvc.perform(post("/api/auth/sync-user")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk());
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

    private JsonNode createPoll(String token, String eventId, String question, String status, boolean multiple, int expectedStatus)
            throws Exception {
        return postJson(
                "/api/events/" + eventId + "/polls",
                token,
                """
                        %s
                        """.formatted(pollBody(question, status, multiple)),
                expectedStatus
        );
    }

    private String pollBody(String question, String status, boolean multiple) {
        return """
                {
                  "question": "%s",
                  "description": "Quick event poll",
                  "status": "%s",
                  "allowMultipleChoices": %s,
                  "anonymousResults": true,
                  "closesAt": "%s",
                  "options": [
                    { "optionText": "Option A", "sortOrder": 0 },
                    { "optionText": "Option B", "sortOrder": 1 }
                  ]
                }
                """.formatted(question, status, multiple, Instant.now().plusSeconds(3600));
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

    private void vote(String token, String pollId, String optionIdsJsonBodyFragment, int expectedStatus) throws Exception {
        postJson(
                "/api/polls/" + pollId + "/vote",
                token,
                """
                        {
                          "optionIds": ["%s"]
                        }
                        """.formatted(optionIdsJsonBodyFragment),
                expectedStatus
        );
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

        if (response == null || response.isBlank()) {
            return objectMapper.createObjectNode();
        }
        return objectMapper.readTree(response);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
