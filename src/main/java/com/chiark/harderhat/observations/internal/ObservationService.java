package com.chiark.harderhat.observations.internal;

import com.chiark.harderhat.observations.DraftObservation;
import com.chiark.harderhat.observations.Observation;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
class ObservationService {

  private final ObservationRepository repository;
  private final ObservationMapper mapper;

  ObservationService(ObservationRepository repository, ObservationMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  List<Observation> getAll() {
    return repository.findAll().stream()
        .map(mapper::toDomain)
        .toList();
  }

  Optional<Observation> getById(UUID observationId) {
    return repository.findById(observationId).map(mapper::toDomain);
  }

  DraftObservation createDraft() {
    ObservationEntity entity = ObservationEntity.builder()
        .status("DRAFT")
        .createdAt(Instant.now())
        .build();
    ObservationEntity saved = repository.save(entity);
    return (DraftObservation) mapper.toDomain(saved);
  }
}
