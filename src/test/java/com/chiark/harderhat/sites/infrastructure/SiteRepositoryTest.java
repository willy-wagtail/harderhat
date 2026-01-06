package com.chiark.harderhat.sites.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class SiteRepositoryTest {

  @Autowired
  SiteRepository repository;

  @Test
  void save_findAll_findById() {
    UUID primaryContractorId = UUID.randomUUID();

    SiteEntity entity = SiteEntity.builder()
        .name("Test Site")
        .primaryContractorId(primaryContractorId)
        .build();

    // save
    SiteEntity savedEntity = repository.save(entity);

    assertThat(savedEntity.getId()).isNotNull();
    assertThat(savedEntity.getName()).isEqualTo("Test Site");
    assertThat(savedEntity.getPrimaryContractorId()).isEqualTo(primaryContractorId);

    // findAll
    List<SiteEntity> findAllResult = repository.findAll();

    assertThat(findAllResult)
        .hasSize(1)
        .first()
        .isEqualTo(savedEntity);

    // findById
    SiteEntity findByIdResult = repository.findById(savedEntity.getId()).orElse(null);

    assertThat(findByIdResult).isEqualTo(savedEntity);
  }

  @Test
  void save_withLocations_cascadesPersist() {
    SiteEntity site = SiteEntity.builder()
        .name("Site With Locations")
        .primaryContractorId(UUID.randomUUID())
        .build();

    SiteLocationEntity location1 = SiteLocationEntity.builder()
        .name("Building A")
        .site(site)
        .build();

    SiteLocationEntity location2 = SiteLocationEntity.builder()
        .name("Building B")
        .site(site)
        .build();

    site.getLocations().add(location1);
    site.getLocations().add(location2);

    // save site - should cascade to locations
    SiteEntity savedSite = repository.save(site);

    assertThat(savedSite.getId()).isNotNull();

    assertThat(savedSite.getLocations())
        .hasSize(2)
        .allSatisfy(loc -> assertThat(loc.getId()).isNotNull())
        .extracting(SiteLocationEntity::getName)
        .containsExactlyInAnyOrder("Building A", "Building B");
  }

  @Test
  void save_removeLocation_orphanRemoval() {
    SiteEntity site = SiteEntity.builder()
        .name("Site For Removal Test")
        .primaryContractorId(UUID.randomUUID())
        .build();

    SiteLocationEntity location = SiteLocationEntity.builder()
        .name("Location To Remove")
        .site(site)
        .build();

    site.getLocations().add(location);
    SiteEntity savedSite = repository.save(site);

    assertThat(savedSite.getLocations()).hasSize(1);

    // remove location from site
    savedSite.getLocations().clear();
    SiteEntity updatedSite = repository.save(savedSite);

    // verify location was removed (orphanRemoval = true)
    assertThat(updatedSite.getLocations()).isEmpty();

    // reload from DB to confirm
    SiteEntity reloadedSite = repository.findById(savedSite.getId()).orElseThrow();
    assertThat(reloadedSite.getLocations()).isEmpty();
  }
}
