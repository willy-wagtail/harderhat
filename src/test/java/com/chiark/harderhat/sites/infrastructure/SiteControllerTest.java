package com.chiark.harderhat.sites.infrastructure;

import com.chiark.harderhat.contractors.ContractorService;
import com.chiark.harderhat.contractors.infrastructure.ContractorDataAdapter;
import com.chiark.harderhat.contractors.infrastructure.ContractorEntity;
import com.chiark.harderhat.contractors.infrastructure.ContractorMapper;
import com.chiark.harderhat.sites.SiteService;
import com.chiark.harderhat.sites.models.Site;
import com.chiark.harderhat.sites.models.SiteLocation;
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

@WebMvcTest(SiteController.class)
class SiteControllerTest {

  private static final UUID TEST_CONTRACTOR_ID = UUID.randomUUID();

  @Autowired
  MockMvcTester mockMvcTester;

  @Autowired
  JsonMapper jsonMapper;

  @Autowired
  SiteDataAdapter siteDataAdapter;

  @Autowired
  ContractorDataAdapter contractorDataAdapter;

  @BeforeEach
  void setUp() {
    siteDataAdapter.clear();
    contractorDataAdapter.clear();
    createTestContractor();
  }

  private void createTestContractor() {
    var contractorEntity = ContractorEntity.builder()
        .id(TEST_CONTRACTOR_ID)
        .name("Test Contractor")
        .build();
    contractorDataAdapter.save(contractorEntity);
  }

  @Test
  void getAll() {
    mockMvcTester
        .get()
        .uri("/sites")
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$")
        .asArray()
        .isEmpty();
  }

  @Test
  void create_returnsSite() {
    var requestBody = """
        {
          "name": "Main Construction Site",
          "primaryContractorId": "%s"
        }
        """.formatted(TEST_CONTRACTOR_ID);

    mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .convertTo(Site.class)
        .satisfies(site -> {
          assertThat(site.id()).isNotNull();
          assertThat(site.name()).isEqualTo("Main Construction Site");
          assertThat(site.primaryContractorId()).isEqualTo(TEST_CONTRACTOR_ID);
          assertThat(site.locations()).isEmpty();
        });
  }

  @Test
  void create_withLocations_returnsSiteWithLocations() {
    var requestBody = """
        {
          "name": "Site With Locations",
          "primaryContractorId": "%s",
          "locations": [
            { "name": "Building A" },
            { "name": "Building B" }
          ]
        }
        """.formatted(TEST_CONTRACTOR_ID);

    mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .convertTo(Site.class)
        .satisfies(site -> {
          assertThat(site.id()).isNotNull();
          assertThat(site.name()).isEqualTo("Site With Locations");
          assertThat(site.primaryContractorId()).isEqualTo(TEST_CONTRACTOR_ID);
          assertThat(site.locations())
              .hasSize(2)
              .extracting(SiteLocation::name)
              .containsExactlyInAnyOrder("Building A", "Building B");
        });
  }

  @Test
  void getById_returns404() {
    mockMvcTester
        .get()
        .uri("/sites/{id}", UUID.randomUUID())
        .assertThat()
        .hasStatus(404);
  }

  @Test
  void getById() throws Exception {
    var requestBody = """
        {
          "name": "Test Site",
          "primaryContractorId": "%s"
        }
        """.formatted(TEST_CONTRACTOR_ID);

    var createResult = mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .exchange();

    assertThat(createResult).hasStatusOk();

    var createdSite = jsonMapper.readValue(
        createResult.getResponse().getContentAsString(),
        Site.class
    );

    mockMvcTester
        .get()
        .uri("/sites/{id}", createdSite.id())
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .convertTo(Site.class)
        .satisfies(site -> {
          assertThat(site.id()).isEqualTo(createdSite.id());
          assertThat(site.name()).isEqualTo(createdSite.name());
          assertThat(site.primaryContractorId()).isEqualTo(createdSite.primaryContractorId());
        });
  }

  @Test
  void getLocations() throws Exception {
    var requestBody = """
        {
          "name": "Empty Site",
          "primaryContractorId": "%s"
        }
        """.formatted(TEST_CONTRACTOR_ID);

    var createResult = mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .exchange();

    var createdSite = jsonMapper.readValue(
        createResult.getResponse().getContentAsString(),
        Site.class
    );

    mockMvcTester
        .get()
        .uri("/sites/{siteId}/locations", createdSite.id())
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$")
        .asArray()
        .isEmpty();
  }

  @Test
  void createLocation_addsNewLocationToSite() throws Exception {
    var siteRequestBody = """
        {
          "name": "Site For Location Test",
          "primaryContractorId": "%s"
        }
        """.formatted(TEST_CONTRACTOR_ID);

    var createSiteResult = mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(siteRequestBody)
        .exchange();

    var createdSite = jsonMapper.readValue(
        createSiteResult.getResponse().getContentAsString(),
        Site.class
    );

    var createLocationBody = """
        { "name": "New Location" }
        """;

    mockMvcTester
        .post()
        .uri("/sites/{siteId}/locations/creation", createdSite.id())
        .contentType(MediaType.APPLICATION_JSON)
        .content(createLocationBody)
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .convertTo(SiteLocation.class)
        .satisfies(location -> {
          assertThat(location.id()).isNotNull();
          assertThat(location.name()).isEqualTo("New Location");
        });

    mockMvcTester
        .get()
        .uri("/sites/{siteId}/locations", createdSite.id())
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$")
        .asArray()
        .hasSize(1);
  }

  @Test
  void deleteLocation_removesLocationFromSite() throws Exception {
    var siteRequestBody = """
        {
          "name": "Site For Delete Test",
          "primaryContractorId": "%s",
          "locations": [
            { "name": "Location To Delete" }
          ]
        }
        """.formatted(TEST_CONTRACTOR_ID);

    var createSiteResult = mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(siteRequestBody)
        .exchange();

    var createdSite = jsonMapper.readValue(
        createSiteResult.getResponse().getContentAsString(),
        Site.class
    );

    var locationId = createdSite.locations().getFirst().id();

    mockMvcTester
        .delete()
        .uri("/sites/{siteId}/locations/{locationId}", createdSite.id(), locationId)
        .assertThat()
        .hasStatus(204);

    mockMvcTester
        .get()
        .uri("/sites/{siteId}/locations", createdSite.id())
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$")
        .asArray()
        .isEmpty();
  }

  @Test
  void getLocations_returns404_whenSiteNotFound() {
    mockMvcTester
        .get()
        .uri("/sites/{siteId}/locations", UUID.randomUUID())
        .assertThat()
        .hasStatus(404);
  }

  @Test
  void getAll_withPrimaryContractorId_filtersSites() throws Exception {
    var requestBody = """
        {
          "name": "Contractor Site",
          "primaryContractorId": "%s"
        }
        """.formatted(TEST_CONTRACTOR_ID);

    mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestBody)
        .exchange();

    mockMvcTester
        .get()
        .uri("/sites?primaryContractorId={contractorId}", TEST_CONTRACTOR_ID)
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$")
        .asArray()
        .hasSize(1);

    mockMvcTester
        .get()
        .uri("/sites?primaryContractorId={contractorId}", UUID.randomUUID())
        .assertThat()
        .hasStatusOk()
        .bodyJson()
        .extractingPath("$")
        .asArray()
        .isEmpty();
  }

  @TestConfiguration
  static class Config {
    @Bean
    SiteDataAdapter siteDataAdapter() {
      return SiteDataAdapter.createNull();
    }

    @Bean
    ContractorDataAdapter contractorDataAdapter() {
      return ContractorDataAdapter.createNull();
    }

    @Bean
    ContractorService contractorService(ContractorDataAdapter contractorDataAdapter) {
      return new ContractorService(contractorDataAdapter, new ContractorMapper());
    }

    @Bean
    SiteService siteService(SiteDataAdapter siteDataAdapter, ContractorService contractorService) {
      return new SiteService(
          siteDataAdapter,
          new SiteMapper(new SiteLocationMapper()),
          contractorService
      );
    }
  }
}
