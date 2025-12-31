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
    // Given
    Instant createdAt = Instant.now();

    ObservationEntity entity = ObservationEntity.builder()
        .status("DRAFT")
        .createdAt(createdAt)
        .build();

    // When
    ObservationEntity savedEntity = repository.save(entity);

    // Then
    assertThat(savedEntity.getId()).isNotNull();

    // When
    List<ObservationEntity> findAllResult = repository.findAll();

    // Then
    assertThat(findAllResult)
        .hasSize(1)
        .first()
        .isEqualTo(savedEntity);

    // When
    ObservationEntity findByIdResult = repository.findById(savedEntity.getId()).orElse(null);

    // Then
    assertThat(findByIdResult).isEqualTo(savedEntity);
  }
}
