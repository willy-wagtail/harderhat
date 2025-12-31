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
) implements Observation, ObservationSubmissionResult {

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.PENDING_TRIAGE;
  }
}
