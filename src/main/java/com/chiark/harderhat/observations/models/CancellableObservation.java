package com.chiark.harderhat.observations.models;

import java.time.Instant;

public sealed interface CancellableObservation
    permits DraftObservation, PendingTriageObservation, ActionCreatedObservation {

  CancelledObservation cancel(Instant cancelledAt);
}
