package com.chiark.harderhat.observations;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Observations move in one of the following state flows:
 * <p>
 * 1) DRAFT > PENDING_TRIAGE > ACTION_CREATED > CLOSED
 * 2) DRAFT > CANCELLED
 * 3) DRAFT > PENDING_TRIAGE > CANCELLED
 * 4) DRAFT > PENDING_TRIAGE > ACTION_CREATED > CANCELLED
 */

public sealed interface Observation permits DraftObservation, PendingTriageObservation, ActionCreatedObservation, ClosedObservation, CancelledObservation {

  UUID id();

  ObservationStatus status();

  Instant createdAt();

  @Nullable
  Instant observedAt();

  @Nullable
  String observerName();

  @Nullable
  String reportingSubcontractor();

  @Nullable
  String observation();

  @Nullable
  String primaryLocation();

  @Nullable
  String locationDescription();

  @Nullable
  ObservationType observationType();

  @Nullable
  String actionsTaken();

  @Nullable
  Boolean resolved();

  @Nullable
  Set<UUID> uploadedEvidence();
}
