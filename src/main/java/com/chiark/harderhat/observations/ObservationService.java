package com.chiark.harderhat.observations;

import com.chiark.harderhat.observations.infrastructure.ObservationDataAdapter;
import com.chiark.harderhat.observations.infrastructure.ObservationEntity;
import com.chiark.harderhat.observations.infrastructure.ObservationMapper;
import com.chiark.harderhat.observations.models.*;
import com.chiark.harderhat.observations.models.exceptions.InvalidObservationStateException;
import com.chiark.harderhat.observations.models.exceptions.ObservationNotFoundException;
import com.chiark.harderhat.observations.models.requests.CreateDraftObservationRequest;
import com.chiark.harderhat.observations.models.requests.SubmitObservationRequest;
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
    // todo: consider siteId when getting all observations

    return adapter
        .findAll()
        .stream()
        .map(mapper::toDomain)
        .toList();
  }

  public Optional<Observation> getById(UUID observationId) {
    return adapter.findById(observationId).map(mapper::toDomain);
  }

  public DraftObservation createDraft(CreateDraftObservationRequest request) {
    requireSiteIdExists(request.siteId());

    ObservationEntity entity = ObservationEntity.builder()
        .status("DRAFT")
        .createdAt(Instant.now())
        .build();

    ObservationEntity saved = adapter.save(entity);

    return (DraftObservation) mapper.toDomain(saved);
  }

  public ObservationSubmissionResult submitDraft(UUID observationId, SubmitObservationRequest request) {
    Observation observation = adapter
        .findById(observationId)
        .map(mapper::toDomain)
        .orElseThrow(() -> new ObservationNotFoundException(observationId));

    if (!(observation instanceof DraftObservation draft)) {
      throw new InvalidObservationStateException(
          observationId, observation.status().name(), "a submittable state");
    }

    requireEvidenceIdsExist(request);

    DraftObservation updated = new DraftObservation(
        draft.id(),
        draft.createdAt(),
        request.observedAt(),
        request.observerName(),
        request.reportingSubcontractor(),
        request.observation(),
        request.primaryLocation(),
        request.locationDescription(),
        request.observationType(),
        request.actionsTaken(),
        request.resolved(),
        request.uploadedEvidence()
    );

    ObservationSubmissionResult submitted = updated.submit(Instant.now());
    adapter.save(mapper.toEntity((Observation) submitted));
    return submitted;
  }

  public CancelledObservation cancelObservation(UUID observationId) {
    Observation observation = adapter
        .findById(observationId)
        .map(mapper::toDomain)
        .orElseThrow(() -> new ObservationNotFoundException(observationId));

    if (!(observation instanceof CancellableObservation cancellable)) {
      throw new InvalidObservationStateException(
          observationId, observation.status().name(), "a cancellable state");
    }

    CancelledObservation cancelled = cancellable.cancel(Instant.now());
    adapter.save(mapper.toEntity(cancelled));
    return cancelled;
  }

  private void requireEvidenceIdsExist(SubmitObservationRequest request) {
    // todo: validate evidence ids exist
  }

  private void requireSiteIdExists(UUID siteId) {
    // todo: validate siteId exists
  }
}
