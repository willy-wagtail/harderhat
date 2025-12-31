package com.chiark.harderhat.observations.models.requests;

import com.chiark.harderhat.observations.models.ObservationType;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record SubmitObservationRequest(
    Instant observedAt,
    String observerName,
    String reportingSubcontractor,
    String observation,
    String primaryLocation,
    @Nullable String locationDescription,
    ObservationType observationType,
    @Nullable String actionsTaken,
    Boolean resolved,
    @Nullable Set<UUID> uploadedEvidence
) {
}
