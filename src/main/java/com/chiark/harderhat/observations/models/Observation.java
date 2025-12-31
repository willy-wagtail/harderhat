package com.chiark.harderhat.observations.models;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public sealed interface Observation permits DraftObservation, PendingTriageObservation, ActionCreatedObservation, ClosedObservation, ResolvedObservation, CancelledObservation {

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
