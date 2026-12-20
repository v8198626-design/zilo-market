package com.wheelo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CarImageAuditTests {
    @Autowired private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @WithMockUser(roles = "ADMIN")
    void auditConfirmsEveryCatalogModelHasAnImage() throws Exception {
        String response = mockMvc.perform(get("/api/admin/car-images/audit"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        JsonNode audit = objectMapper.readTree(response);

        assertTrue(audit.path("modelCount").asInt() > 0);
        assertEquals(0, audit.path("modelsWithoutImage").asInt());
        assertEquals(audit.path("modelCount").asInt(), audit.path("models").size());
        for (JsonNode model : audit.path("models")) {
            assertFalse(model.path("imageUrl").asText().isBlank());
        }
        long resolvedCount = 0;
        var counts = audit.path("counts").fields();
        while (counts.hasNext()) resolvedCount += counts.next().getValue().asLong();
        assertEquals(audit.path("modelCount").asLong(), resolvedCount);
    }

    @Test
    void coverageAuditRequiresAnAdminRole() throws Exception {
        mockMvc.perform(get("/api/admin/car-images/audit"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void missingRealImagesDownloadsCsvWithRequiredColumns() throws Exception {
        String csv = mockMvc.perform(get("/api/admin/car-images/missing.csv"))
            .andExpect(status().isOk())
            .andExpect(result -> assertEquals("text/csv", result.getResponse().getContentType()))
            .andExpect(result -> assertNotNull(result.getResponse().getHeader("Content-Disposition")))
            .andReturn().getResponse().getContentAsString();

        assertTrue(csv.startsWith("make,model,body_type,years,reason\r\n"));
    }
}
