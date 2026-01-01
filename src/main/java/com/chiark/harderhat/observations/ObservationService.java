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
    ObservationEntity entity = adapter
        .findById(observationId)
        .orElseThrow(() -> new ObservationNotFoundException(observationId));

    requireStatus(entity, ObservationStatus.DRAFT);
    requireEvidenceIdExists(entity);

    ObservationStatus nextStatus = request.resolved().equals(Boolean.TRUE)
        ? ObservationStatus.ALREADY_RESOLVED
        : ObservationStatus.PENDING_TRIAGE;

    ObservationEntity updated = ObservationEntity.builder()
        .id(entity.getId())
        .status(nextStatus.name())
        .createdAt(entity.getCreatedAt())
        .observedAt(request.observedAt())
        .observerName(request.observerName())
        .reportingSubcontractor(request.reportingSubcontractor())
        .observation(request.observation())
        .primaryLocation(request.primaryLocation())
        .locationDescription(request.locationDescription())
        .observationType(request.observationType().type().name())
        .riskLikelihood(toRiskLikelihood(request.observationType()))
        .riskSeverity(toRiskSeverity(request.observationType()))
        .actionsTaken(request.actionsTaken())
        .resolved(request.resolved())
        .evidence(request.uploadedEvidence())
        .submittedAt(Instant.now())
        .build();

    ObservationEntity saved = adapter.save(updated);
    return (ObservationSubmissionResult) mapper.toDomain(saved);
  }

  private String toRiskLikelihood(ObservationType type) {
    return type instanceof NegativeObservationType(RiskAssessment riskAssessment)
        ? riskAssessment.likelihood().name()
        : null;
  }

  private String toRiskSeverity(ObservationType type) {
    return type instanceof NegativeObservationType(RiskAssessment riskAssessment)
        ? riskAssessment.severity().name()
        : null;
  }

  private void requireStatus(ObservationEntity entity, ObservationStatus expectedStatus) {
    if (!entity.getStatus().equals(expectedStatus.name())) {
      throw new InvalidObservationStateException(entity.getId(), entity.getStatus(), expectedStatus.name());
    }
  }

  private void requireEvidenceIdExists(ObservationEntity entity) {
    // todo: validate evidence ids exist
  }

  private void requireSiteIdExists(UUID siteId) {
    // todo: validate siteId exists
  }
}
