package com.chiark.harderhat.observations.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record PendingTriageObservation(
    UUID id,
    Instant createdAt,
    Instant observedAt,
    String observerName,
    String reportingSubcontractor,
    String observation,
    String primaryLocation,
    @Nullable String locationDescription,
    ObservationType observationType,
    @Nullable String actionsTaken,
    Boolean resolved,
    @Nullable Set<UUID> uploadedEvidence,
    Instant submittedAt
) implements Observation, ObservationSubmissionResult, CancellableObservation {

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.PENDING_TRIAGE;
  }

  @Override
  public CancelledObservation cancel(Instant cancelledAt) {
    return new CancelledObservation(
        id, createdAt, observedAt, observerName, reportingSubcontractor,
        observation, primaryLocation, locationDescription, observationType,
        actionsTaken, resolved, uploadedEvidence,
        submittedAt,
        null,
        cancelledAt
    );
  }
}
