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

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class MarketplaceEndpointTests {
    @LocalServerPort private int port;

    @Test void catalogUsedCarsAndPlansRespond() throws Exception {
        assertEquals(200,get("/api/catalog/brands").statusCode());
        assertEquals(200,get("/api/catalog/cities").statusCode());
        assertEquals(200,get("/api/catalog/models").statusCode());
        assertEquals(200,get("/api/used-cars").statusCode());
        assertEquals(200,get("/api/plans").statusCode());
    }

    @Test void emiLeadAndAssistantRespond() throws Exception {
        HttpResponse<String> emi=post("/api/emi/calculate","{\"principal\":1000000,\"annualRate\":9,\"tenureMonths\":60}");
        assertEquals(200,emi.statusCode());
        assertTrue(emi.body().contains("monthlyPayment"));

        HttpResponse<String> lead=post("/api/leads/general","{\"fullName\":\"New Buyer\",\"email\":\"buyer@example.com\",\"phone\":\"9876543210\",\"city\":\"Pune\",\"message\":\"Please contact me\"}");
        assertEquals(200,lead.statusCode());

        HttpResponse<String> assistant=post("/api/ai/chat","{\"message\":\"Help me calculate EMI\"}");
        assertEquals(200,assistant.statusCode());
        assertTrue(assistant.body().contains("EMI"));
    }

    private HttpResponse<String> get(String path) throws Exception{
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder().uri(URI.create("http://localhost:"+port+path)).GET().build(),HttpResponse.BodyHandlers.ofString());
    }
    private HttpResponse<String> post(String path,String body) throws Exception{
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder().uri(URI.create("http://localhost:"+port+path)).header("Content-Type","application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
    }
}
