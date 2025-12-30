package com.chiark.harderhat.observations;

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
}
