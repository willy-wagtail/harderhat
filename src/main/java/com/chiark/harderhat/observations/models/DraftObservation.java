package com.chiark.harderhat.observations.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record DraftObservation(
    UUID id,
    Instant createdAt,
    @Nullable Instant observedAt,
    @Nullable String observerName,
    @Nullable String reportingSubcontractor,
    @Nullable String observation,
    @Nullable String primaryLocation,
    @Nullable String locationDescription,
    @Nullable ObservationType observationType,
    @Nullable String actionsTaken,
    @Nullable Boolean resolved,
    @Nullable Set<UUID> uploadedEvidence
) implements Observation, CancellableObservation, SubmittableObservation {

  public DraftObservation(UUID id) {
    this(id, Instant.now(), null, null, null, null, null, null, null, null, null, null);
  }

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.DRAFT;
  }

  @Override
  public CancelledObservation cancel(Instant cancelledAt) {
    return new CancelledObservation(
        id, createdAt, observedAt, observerName, reportingSubcontractor,
        observation, primaryLocation, locationDescription, observationType,
        actionsTaken, resolved, uploadedEvidence,
        null,
        null,
        cancelledAt
    );
  }

  @Override
  public ObservationSubmissionResult submit(Instant submittedAt) {
    if (Objects.equals(resolved, Boolean.TRUE)) {
      return new ResolvedObservation(
          id, createdAt, observedAt, observerName,
          reportingSubcontractor, observation,
          primaryLocation, locationDescription,
          observationType, actionsTaken,
          uploadedEvidence, submittedAt
      );
    }

    return new PendingTriageObservation(
        id, createdAt, observedAt, observerName,
        reportingSubcontractor, observation,
        primaryLocation, locationDescription,
        observationType, actionsTaken,
        resolved, uploadedEvidence, submittedAt
    );
  }
}
