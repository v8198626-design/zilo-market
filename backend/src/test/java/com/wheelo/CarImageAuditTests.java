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

import java.util.HashMap;
import java.util.Map;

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
        Map<String, String> packagedImages = new HashMap<>(Map.of(
            "Porsche:911", "/cars/porsche/911.jpg",
            "Audi:A3", "/cars/audi/a3.jpg",
            "Audi:A4", "/cars/audi/a4.jpg"
        ));
        for (JsonNode model : audit.path("models")) {
            assertFalse(model.path("imageUrl").asText().isBlank());
            String modelKey = model.path("make").asText() + ":" + model.path("model").asText();
            if (packagedImages.containsKey(modelKey)) {
                assertEquals("local", model.path("imageSource").asText());
                assertEquals(packagedImages.remove(modelKey), model.path("imageUrl").asText());
            }
        }
        assertTrue(packagedImages.isEmpty(), "Each packaged image must match a catalog model");
        long resolvedCount = 0;
        var counts = audit.path("counts").fields();
        while (counts.hasNext()) resolvedCount += counts.next().getValue().asLong();
        assertEquals(audit.path("modelCount").asLong(), resolvedCount);
    }

    @Test
    void packagedCarImagesAreServedAsJpeg() throws Exception {
        for (String path : new String[] {
            "/cars/porsche/911.jpg",
            "/cars/audi/a3.jpg",
            "/cars/audi/a4.jpg"
        }) {
            mockMvc.perform(get(path))
                .andExpect(status().isOk())
                .andExpect(result -> assertEquals("image/jpeg", result.getResponse().getContentType()));
        }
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
