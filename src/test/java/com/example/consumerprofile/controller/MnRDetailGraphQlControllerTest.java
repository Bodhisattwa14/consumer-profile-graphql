package com.example.consumerprofile.controller;

import com.example.consumerprofile.dto.AuthRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class MnRDetailGraphQlControllerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private HttpHeaders headers;

    @BeforeEach
    void setUp() throws Exception {
        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setContentType(MediaType.APPLICATION_JSON);

        String authPayload = objectMapper.writeValueAsString(new AuthRequest("apiuser", "changeit"));
        String authResponse = restTemplate.postForObject(
                "/api/auth/token",
                new HttpEntity<>(authPayload, authHeaders),
                String.class
        );
        JsonNode tokenResponse = objectMapper.readTree(authResponse);

        headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(tokenResponse.get("accessToken").asText());
    }

    @Test
    void shouldReturnProjectedJsonFields() throws Exception {
        String graphqlPayload = """
                {
                  "query": "query { mnRDetail(id: 1, fields: [\\"profile.firstName\\", \\"preferences.notifications.email\\", \\"addresses.0.city\\"]) }"
                }
                """;

        String response = restTemplate.postForObject(
                "/graphql",
                new HttpEntity<>(graphqlPayload, headers),
                String.class
        );

        JsonNode payload = objectMapper.readTree(response);
        assertThat(payload.at("/data/mnRDetail/profile/firstName").asText()).isEqualTo("Ava");
        assertThat(payload.at("/data/mnRDetail/preferences/notifications/email").asBoolean()).isTrue();
        assertThat(payload.at("/data/mnRDetail/addresses/0/city").asText()).isEqualTo("Bengaluru");
    }
}
