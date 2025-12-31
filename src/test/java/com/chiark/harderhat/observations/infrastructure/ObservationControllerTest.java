package com.chiark.harderhat.observations.infrastructure;

import com.chiark.harderhat.observations.ObservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ObservationController.class)
class ObservationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @TestConfiguration
    static class Config {
        @Bean
        ObservationService observationService() {
            return new ObservationService(
                ObservationDataAdapter.createNull(),
                new ObservationMapper()
            );
        }
    }

    @Test
    void getAll_returnsObservationsList() throws Exception {
        mockMvc.perform(get("/observations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void createDraft_returnsDraftObservation() throws Exception {
        mockMvc.perform(post("/observations/draft-creation"))
            // add request body
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void get_returns404_whenObservationNotFound() throws Exception {
        UUID unknownId = UUID.randomUUID();

        mockMvc.perform(get("/observations/{id}", unknownId))
            .andExpect(status().isNotFound());
    }

    @Test
    void get_returnsObservation_whenFound() throws Exception {
        // Create a draft first
        String response = mockMvc.perform(post("/observations/draft-creation"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

        // Extract the ID from the response
        String id = com.jayway.jsonpath.JsonPath.read(response, "$.id");

        // Fetch the created observation
        mockMvc.perform(get("/observations/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.status").value("DRAFT"));
    }
}
