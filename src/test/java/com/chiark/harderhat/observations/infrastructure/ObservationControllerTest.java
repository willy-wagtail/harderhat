package com.chiark.harderhat.observations.infrastructure;

import com.chiark.harderhat.observations.ObservationService;
import com.chiark.harderhat.observations.domain.CreateDraftObservationRequest;
import com.chiark.harderhat.observations.domain.DraftObservation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(ObservationController.class)
class ObservationControllerTest {

  @Autowired
  MockMvcTester mockMvcTester;

  @Autowired
  JsonMapper jsonMapper;

  @Test
  void getAll_returnsObservationsList() {
    var mvcRequest = mockMvcTester
        .get()
        .uri("/observations");

    assertThat(mvcRequest)
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$")
        .asArray();
  }

  @Test
  void createDraft_returnsDraftObservation() {
    var requestBody = """
            {"siteId": "550e8400-e29b-41d4-a716-446655440000"}
        """;

    var mvcRequest = mockMvcTester
        .post()
        .uri("/observations/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody);

    assertThat(mvcRequest)
        .hasStatusOk()
        .bodyJson()
        .convertTo(DraftObservation.class)
        .satisfies(
            draft -> {
              assertThat(draft.id()).isNotNull();
              assertThat(draft.status()).hasToString("DRAFT");
              assertThat(draft.createdAt()).isNotNull();
            }
        );
  }

  @Test
  void getById_returns404_whenNotFound() {
    UUID unknownId = UUID.randomUUID();

    assertThat(mockMvcTester.get().uri("/observations/{id}", unknownId))
        .hasStatus(404);
  }

  @Test
  void getById_returnsObservation_whenFound() throws Exception {
    var request = new CreateDraftObservationRequest(UUID.randomUUID());

    // Create a draft first
    var createResult = mockMvcTester.post().uri("/observations/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(jsonMapper.writeValueAsString(request))
        .exchange();

    assertThat(createResult).hasStatusOk();

    var created = jsonMapper.readValue(
        createResult.getResponse().getContentAsString(),
        DraftObservation.class
    );

    // Fetch the created observation
    assertThat(mockMvcTester.get().uri("/observations/{id}", created.id()))
        .hasStatusOk()
        .bodyJson()
        .convertTo(DraftObservation.class)
        .satisfies(draft -> {
          assertThat(draft.id()).isEqualTo(created.id());
          assertThat(draft.status()).hasToString("DRAFT");
        });
  }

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
}
