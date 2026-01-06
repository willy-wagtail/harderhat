package com.chiark.harderhat.sites.infrastructure;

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

  @Autowired
  MockMvcTester mockMvcTester;

  @Autowired
  JsonMapper jsonMapper;

  @Autowired
  SiteDataAdapter siteDataAdapter;

  @BeforeEach
  void setUp() {
    siteDataAdapter.clear();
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
          "primaryContractorId": "550e8400-e29b-41d4-a716-446655440000"
        }
        """;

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
          assertThat(site.primaryContractorId()).isEqualTo(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"));
          assertThat(site.locations()).isEmpty();
        });
  }

  @Test
  void create_withLocations_returnsSiteWithLocations() {
    var requestBody = """
        {
          "name": "Site With Locations",
          "primaryContractorId": "550e8400-e29b-41d4-a716-446655440000",
          "locations": [
            { "name": "Building A" },
            { "name": "Building B" }
          ]
        }
        """;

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
          assertThat(site.primaryContractorId()).isEqualTo(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"));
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
          "primaryContractorId": "550e8400-e29b-41d4-a716-446655440000"
        }
        """;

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
          "primaryContractorId": "550e8400-e29b-41d4-a716-446655440000"
        }
        """;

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
    var createSiteBody = """
        {
          "name": "Site For Location Test",
          "primaryContractorId": "550e8400-e29b-41d4-a716-446655440000"
        }
        """;

    var createSiteResult = mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(createSiteBody)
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
    var createSiteBody = """
        {
          "name": "Site For Delete Test",
          "primaryContractorId": "550e8400-e29b-41d4-a716-446655440000",
          "locations": [
            { "name": "Location To Delete" }
          ]
        }
        """;

    var createSiteResult = mockMvcTester
        .post()
        .uri("/sites/creation")
        .contentType(MediaType.APPLICATION_JSON)
        .content(createSiteBody)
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

  @TestConfiguration
  static class Config {
    @Bean
    SiteDataAdapter siteDataAdapter() {
      return SiteDataAdapter.createNull();
    }

    @Bean
    SiteService siteService(SiteDataAdapter siteDataAdapter) {
      return new SiteService(
          siteDataAdapter,
          new SiteMapper(new SiteLocationMapper())
      );
    }
  }
}
