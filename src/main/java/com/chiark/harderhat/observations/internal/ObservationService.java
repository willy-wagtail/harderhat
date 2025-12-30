package com.chiark.harderhat.observations.internal;

import com.chiark.harderhat.observations.DraftObservation;
import com.chiark.harderhat.observations.Observation;
import org.springframework.stereotype.Service;

import java.util.List;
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

    DraftObservation createDraft() {
        var draft = new DraftObservation(UUID.randomUUID());
        var entity = mapper.toEntity(draft);
        var saved = repository.save(entity);
        return (DraftObservation) mapper.toDomain(saved);
    }
}
