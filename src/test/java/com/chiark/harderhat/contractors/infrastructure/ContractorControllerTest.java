package com.chiark.harderhat.contractors.infrastructure;

import com.chiark.harderhat.contractors.ContractorService;
import com.chiark.harderhat.contractors.models.Contractor;
import org.junit.jupiter.api.BeforeEach;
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

@WebMvcTest(ContractorController.class)
class ContractorControllerTest {

  @Autowired
  MockMvcTester mockMvcTester;

  @Autowired
  JsonMapper jsonMapper;

  @Autowired
  ContractorDataAdapter contractorDataAdapter;

  @BeforeEach
  void setUp() {
    contractorDataAdapter.clear();
  }

  @Test
  void getAll_returnsEmptyList() {
    mockMvcTester
        .get()
        .uri("/contractors")
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$")
        .asArray()
        .isEmpty();
  }

  @Test
  void create_returnsContractor() {
    var requestBody = """
        {
          "name": "ABC Construction"
        }
        """;

    mockMvcTester
        .post()
        .uri("/contractors/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .convertTo(Contractor.class)
        .satisfies(contractor -> {
          assertThat(contractor.id()).isNotNull();
          assertThat(contractor.name()).isEqualTo("ABC Construction");
          assertThat(contractor.personIds()).isEmpty();
        });
  }

  @Test
  void create_withPersonIds_returnsContractorWithPersonIds() {
    var requestBody = """
        {
          "name": "XYZ Builders",
          "personIds": ["550e8400-e29b-41d4-a716-446655440001", "550e8400-e29b-41d4-a716-446655440002"]
        }
        """;

    mockMvcTester
        .post()
        .uri("/contractors/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .convertTo(Contractor.class)
        .satisfies(contractor -> {
          assertThat(contractor.id()).isNotNull();
          assertThat(contractor.name()).isEqualTo("XYZ Builders");
          assertThat(contractor.personIds()).hasSize(2);
        });
  }

  @Test
  void getById_returns404_whenNotFound() {
    mockMvcTester
        .get()
        .uri("/contractors/{id}", UUID.randomUUID())
        .assertThat()
        .hasStatus(404);
  }

  @Test
  void getById_returnsContractor() throws Exception {
    var requestBody = """
        {
          "name": "Test Contractor"
        }
        """;

    var createResult = mockMvcTester
        .post()
        .uri("/contractors/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .exchange();

    var createdContractor = jsonMapper.readValue(
        createResult.getResponse().getContentAsString(),
        Contractor.class
    );

    mockMvcTester
        .get()
        .uri("/contractors/{id}", createdContractor.id())
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .convertTo(Contractor.class)
        .satisfies(contractor -> {
          assertThat(contractor.id()).isEqualTo(createdContractor.id());
          assertThat(contractor.name()).isEqualTo("Test Contractor");
        });
  }

  @TestConfiguration
  static class Config {
    @Bean
    ContractorDataAdapter contractorDataAdapter() {
      return ContractorDataAdapter.createNull();
    }

    @Bean
    ContractorMapper contractorMapper() {
      return new ContractorMapper();
    }

    @Bean
    ContractorService contractorService(ContractorDataAdapter adapter, ContractorMapper mapper) {
      return new ContractorService(adapter, mapper);
    }
  }
}
