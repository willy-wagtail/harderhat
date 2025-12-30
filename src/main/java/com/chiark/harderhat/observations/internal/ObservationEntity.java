package com.chiark.harderhat.observations.internal;

import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Table("observations")
record ObservationEntity(
    @Id UUID id,
    String status,
    Instant createdAt,
    @Nullable Instant observedAt,
    @Nullable String observerName,
    @Nullable String reportingSubcontractor,
    @Nullable String observation,
    @Nullable String primaryLocation,
    @Nullable String locationDescription,
    @Nullable String observationType,
    @Nullable String riskLikelihood,
    @Nullable String riskSeverity,
    @Nullable String actionsTaken,
    @Nullable Boolean resolved,
    @Nullable Instant submittedAt,
    @Nullable UUID actionId,
    @Nullable Instant cancelledAt,
    @MappedCollection(idColumn = "observation_id")
    Set<EvidenceRef> evidence
) {
    ObservationEntity(UUID id, String status, Instant createdAt) {
        this(id, status, createdAt, null, null, null, null, null, null, null, null, null, null, null, null, null, null, Set.of());
    }
}

@Table("observation_evidence")
record EvidenceRef(UUID evidenceId) {}
