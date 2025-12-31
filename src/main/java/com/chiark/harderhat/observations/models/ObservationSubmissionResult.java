package com.chiark.harderhat.observations.models;

public sealed interface ObservationSubmissionResult permits PendingTriageObservation, ResolvedObservation {}
