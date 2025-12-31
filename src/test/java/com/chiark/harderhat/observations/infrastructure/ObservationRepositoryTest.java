package com.chiark.harderhat.observations.infrastructure;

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
  void save_findAll_findById() {
    Instant createdAt = Instant.now();

    ObservationEntity entity = ObservationEntity.builder()
        .status("DRAFT")
        .createdAt(createdAt)
        .build();

    // save
    ObservationEntity savedEntity = repository.save(entity);

    assertThat(savedEntity.getId()).isNotNull();

    // findAll
    List<ObservationEntity> findAllResult = repository.findAll();

    assertThat(findAllResult)
        .hasSize(1)
        .first()
        .isEqualTo(savedEntity);

    // findById
    ObservationEntity findByIdResult = repository.findById(savedEntity.getId()).orElse(null);

    assertThat(findByIdResult).isEqualTo(savedEntity);
  }
}
