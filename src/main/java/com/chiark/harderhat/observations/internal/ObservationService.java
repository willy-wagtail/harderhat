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

  private final ObservationDataAdapter adapter;
  private final ObservationMapper mapper;

  ObservationService(ObservationDataAdapter adapter, ObservationMapper mapper) {
    this.adapter = adapter;
    this.mapper = mapper;
  }

  List<Observation> getAll() {
    return adapter.findAll().stream()
        .map(mapper::toDomain)
        .toList();
  }

  Optional<Observation> getById(UUID observationId) {
    return adapter.findById(observationId).map(mapper::toDomain);
  }

  DraftObservation createDraft() {
    ObservationEntity entity = ObservationEntity.builder()
        .status("DRAFT")
        .createdAt(Instant.now())
        .build();
    ObservationEntity saved = adapter.save(entity);
    return (DraftObservation) mapper.toDomain(saved);
  }
}
