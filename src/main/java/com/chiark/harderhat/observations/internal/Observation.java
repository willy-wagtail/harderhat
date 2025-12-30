package com.chiark.harderhat.observations.internal;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Workflows permutations:
 * 1) DRAFT -> PENDING_TRIAGE -> ACTION_CREATED -> CLOSED
 * 2) DRAFT -> CANCELLED
 * 3) DRAFT -> PENDING_TRIAGE -> CANCELLED
 * 4) DRAFT -> PENDING_TRIAGE -> ACTION_CREATED -> CANCELLED
 */

enum ObservationStatus {
  DRAFT,
  PENDING_TRIAGE,
  ACTION_CREATED,
  CLOSED,
  CANCELLED
}

sealed interface Observation permits DraftObservation, PendingTriageObservation, ActionCreatedObservation, ClosedObservation, CancelledObservation {
  UUID id();

  ObservationStatus status();
}

record DraftObservation(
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
    @Nullable List<UUID> uploadedEvidence

) implements Observation {
  DraftObservation(UUID id) {
    this(id, Instant.now(), null, null, null, null, null, null, null, null, null, null);
  }

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.DRAFT;
  }
}

record PendingTriageObservation(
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
    @Nullable List<UUID> uploadedEvidence,
    Instant submittedAt
) implements Observation {

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.PENDING_TRIAGE;
  }
}

record ActionCreatedObservation(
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
    @Nullable List<UUID> uploadedEvidence,
    Instant submittedAt,
    UUID actionId
) implements Observation {

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.ACTION_CREATED;
  }
}

record ClosedObservation(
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
    @Nullable List<UUID> uploadedEvidence,
    Instant submittedAt,
    UUID actionId
) implements Observation {

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.CLOSED;
  }
}


record CancelledObservation(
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
    @Nullable List<UUID> uploadedEvidence,
    Instant submittedAt,
    @Nullable UUID actionId,
    Instant cancelledAt
) implements Observation {

  @Override
  @JsonProperty
  public ObservationStatus status() {
    return ObservationStatus.CANCELLED;
  }
}
