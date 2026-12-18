package com.cardekho;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthEndpointTests {
    @LocalServerPort
    private int port;

    @Test
    void healthEndpointIsPublic() throws Exception {
        HttpResponse<String> response = post("/api/health", null);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"status\":\"UP\""));
    }

    @Test
    void registerLoginAndDuplicateValidationWork() throws Exception {
        String registration = "{\"fullName\":\"Test User\",\"email\":\"endpoint-test@cardekho.local\",\"phone\":\"9800000000\",\"password\":\"Password123!\"}";
        HttpResponse<String> first = post("/api/auth/register", registration);
        assertEquals(200, first.statusCode());
        assertTrue(first.body().contains("\"token\""));

        HttpResponse<String> duplicate = post("/api/auth/register", registration);
        assertEquals(409, duplicate.statusCode());

        String login = "{\"email\":\"user@cardekho.local\",\"password\":\"Password123!\"}";
        HttpResponse<String> loginResponse = post("/api/auth/login", login);
        assertEquals(200, loginResponse.statusCode());
        assertTrue(loginResponse.body().contains("\"roles\":[\"USER\"]"));

        HttpResponse<String> denied = post("/api/auth/login",
            "{\"email\":\"user@cardekho.local\",\"password\":\"wrong-password\"}");
        assertEquals(401, denied.statusCode());
    }

    @Test
    void dealerRegistrationCreatesDealerAccount() throws Exception {
        String registration = "{\"fullName\":\"Endpoint Dealer\",\"email\":\"endpoint-dealer@cardekho.local\",\"phone\":\"9800000001\",\"password\":\"Password123!\",\"businessName\":\"Endpoint Motors\",\"registrationNumber\":\"END-001\",\"city\":\"Pune\",\"address\":\"Koregaon Park\"}";
        HttpResponse<String> response = post("/api/auth/dealer/register", registration);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"DEALER\""));
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + path));
        if (body == null) {
            builder.GET();
        } else {
            builder.header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body));
        }
        return HttpClient.newHttpClient().send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
