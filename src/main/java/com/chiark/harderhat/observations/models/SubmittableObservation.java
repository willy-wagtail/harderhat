package com.chiark.harderhat.observations.models;

import java.time.Instant;

public sealed interface SubmittableObservation permits DraftObservation {

  ObservationSubmissionResult submit(Instant submittedAt);
}
