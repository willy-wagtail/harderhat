package com.chiark.harderhat.observations.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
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
) implements Observation {

  public DraftObservation(UUID id) {
    this(id, Instant.now(), null, null, null, null, null, null, null, null, null, null);
  }

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.DRAFT;
  }
}
