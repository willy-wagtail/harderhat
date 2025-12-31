package com.chiark.harderhat.observations.internal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ObservationRepositoryTest {

  @Autowired
  ObservationRepository repository;

  @Test
  void saveAndFindAll() {
    ObservationEntity entity = ObservationEntity.builder()
        .status("DRAFT")
        .createdAt(Instant.now())
        .build();

    repository.save(entity);
    List<ObservationEntity> results = repository.findAll();

    assertThat(results)
        .hasSize(1)
        .first()
        .extracting(ObservationEntity::getStatus)
        .isEqualTo("DRAFT");
  }
}
