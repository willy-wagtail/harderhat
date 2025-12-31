package com.chiark.harderhat.observations.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record ResolvedObservation(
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
    @Nullable Set<UUID> uploadedEvidence,
    Instant submittedAt
) implements Observation, ObservationSubmissionResult {

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.ALREADY_RESOLVED;
  }

  @Override
  public Boolean resolved() {
    return true;
  }
}
