package com.chiark.harderhat.observations;

import com.chiark.harderhat.observations.infrastructure.ObservationDataAdapter;
import com.chiark.harderhat.observations.infrastructure.ObservationEntity;
import com.chiark.harderhat.observations.infrastructure.ObservationMapper;
import com.chiark.harderhat.observations.domain.DraftObservation;
import com.chiark.harderhat.observations.domain.Observation;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ObservationService {

  private final ObservationDataAdapter adapter;
  private final ObservationMapper mapper;

  public ObservationService(ObservationDataAdapter adapter, ObservationMapper mapper) {
    this.adapter = adapter;
    this.mapper = mapper;
  }

  public List<Observation> getAll() {
    return adapter.findAll().stream()
        .map(mapper::toDomain)
        .toList();
  }

  public Optional<Observation> getById(UUID observationId) {
    return adapter.findById(observationId).map(mapper::toDomain);
  }

  public DraftObservation createDraft(UUID siteId) {
    // todo validate siteId exists
    // todo need a mapping between sites and observations

    ObservationEntity entity = ObservationEntity.builder()
        .status("DRAFT")
        .createdAt(Instant.now())
        .build();

    ObservationEntity saved = adapter.save(entity);

    return (DraftObservation) mapper.toDomain(saved);
  }
}
