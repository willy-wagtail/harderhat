package com.chiark.harderhat.observations.infrastructure;

import com.chiark.harderhat.observations.ObservationService;
import com.chiark.harderhat.observations.models.DraftObservation;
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
    assertThat(
        mockMvcTester
            .get()
            .uri("/observations")
    )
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

    assertThat(
        mockMvcTester
            .post()
            .uri("/observations/creation")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody)
    )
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
    assertThat(
        mockMvcTester
            .get()
            .uri("/observations/{id}", UUID.randomUUID())
    ).hasStatus(404);
  }

  @Test
  void getById_returnsObservation_whenFound() throws Exception {
    var requestBody = """
            {"siteId": "550e8400-e29b-41d4-a716-446655440000"}
        """;

    var createDraftResult = mockMvcTester
        .post()
        .uri("/observations/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .exchange();

    assertThat(createDraftResult).hasStatusOk();

    var draftObservation = jsonMapper
        .readValue(
            createDraftResult.getResponse().getContentAsString(),
            DraftObservation.class
        );

    assertThat(
        mockMvcTester
            .get()
            .uri("/observations/{id}", draftObservation.id())
    )
        .hasStatusOk()
        .bodyJson()
        .convertTo(DraftObservation.class)
        .satisfies(draft -> {
          assertThat(draft.id()).isEqualTo(draftObservation.id());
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
