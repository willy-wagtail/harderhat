package com.chiark.harderhat.observations.internal;

import com.chiark.harderhat.observations.Observation;
import org.springframework.stereotype.Service;

import java.util.List;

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
}
