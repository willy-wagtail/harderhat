package com.chiark.harderhat.observations.infrastructure;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.*;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "observations")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObservationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String status;

    private Instant createdAt;

    @Nullable
    private Instant observedAt;

    @Nullable
    private String observerName;

    @Nullable
    private String reportingSubcontractor;

    @Nullable
    private String observation;

    @Nullable
    private String primaryLocation;

    @Nullable
    private String locationDescription;

    @Nullable
    private String observationType;

    @Nullable
    private String riskLikelihood;

    @Nullable
    private String riskSeverity;

    @Nullable
    private String actionsTaken;

    @Nullable
    private Boolean resolved;

    @Nullable
    private Instant submittedAt;

    @Nullable
    private UUID actionId;

    @Nullable
    private Instant cancelledAt;

    @ElementCollection
    @CollectionTable(name = "observation_evidence", joinColumns = @JoinColumn(name = "observation_id"))
    @Column(name = "evidence_id")
    private Set<UUID> evidence;
}
