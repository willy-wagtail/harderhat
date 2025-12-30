package com.chiark.harderhat.observations.internal;

import com.chiark.harderhat.observations.*;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
class ObservationMapper {

    Observation toDomain(ObservationEntity entity) {
        return switch (ObservationStatus.valueOf(entity.status())) {
            case DRAFT -> new DraftObservation(
                entity.id(),
                entity.createdAt(),
                entity.observedAt(),
                entity.observerName(),
                entity.reportingSubcontractor(),
                entity.observation(),
                entity.primaryLocation(),
                entity.locationDescription(),
                toObservationType(entity),
                entity.actionsTaken(),
                entity.resolved(),
                toEvidenceIdSet(entity.evidence())
            );
            case PENDING_TRIAGE -> new PendingTriageObservation(
                entity.id(),
                entity.createdAt(),
                entity.observedAt(),
                entity.observerName(),
                entity.reportingSubcontractor(),
                entity.observation(),
                entity.primaryLocation(),
                entity.locationDescription(),
                toObservationType(entity),
                entity.actionsTaken(),
                entity.resolved(),
                toEvidenceIdSet(entity.evidence()),
                entity.submittedAt()
            );
            case ACTION_CREATED -> new ActionCreatedObservation(
                entity.id(),
                entity.createdAt(),
                entity.observedAt(),
                entity.observerName(),
                entity.reportingSubcontractor(),
                entity.observation(),
                entity.primaryLocation(),
                entity.locationDescription(),
                toObservationType(entity),
                entity.actionsTaken(),
                entity.resolved(),
                toEvidenceIdSet(entity.evidence()),
                entity.submittedAt(),
                entity.actionId()
            );
            case CLOSED -> new ClosedObservation(
                entity.id(),
                entity.createdAt(),
                entity.observedAt(),
                entity.observerName(),
                entity.reportingSubcontractor(),
                entity.observation(),
                entity.primaryLocation(),
                entity.locationDescription(),
                toObservationType(entity),
                entity.actionsTaken(),
                entity.resolved(),
                toEvidenceIdSet(entity.evidence()),
                entity.submittedAt(),
                entity.actionId()
            );
            case CANCELLED -> new CancelledObservation(
                entity.id(),
                entity.createdAt(),
                entity.observedAt(),
                entity.observerName(),
                entity.reportingSubcontractor(),
                entity.observation(),
                entity.primaryLocation(),
                entity.locationDescription(),
                toObservationType(entity),
                entity.actionsTaken(),
                entity.resolved(),
                toEvidenceIdSet(entity.evidence()),
                entity.submittedAt(),
                entity.actionId(),
                entity.cancelledAt()
            );
        };
    }

    ObservationEntity toEntity(Observation observation) {
        return switch (observation) {
            case DraftObservation o -> new ObservationEntity(
                o.id(),
                o.status().name(),
                o.createdAt(),
                o.observedAt(),
                o.observerName(),
                o.reportingSubcontractor(),
                o.observation(),
                o.primaryLocation(),
                o.locationDescription(),
                toObservationTypeString(o.observationType()),
                toRiskLikelihood(o.observationType()),
                toRiskSeverity(o.observationType()),
                o.actionsTaken(),
                o.resolved(),
                null,
                null,
                null,
                toEvidenceRefSet(o.uploadedEvidence())
            );
            case PendingTriageObservation o -> new ObservationEntity(
                o.id(),
                o.status().name(),
                o.createdAt(),
                o.observedAt(),
                o.observerName(),
                o.reportingSubcontractor(),
                o.observation(),
                o.primaryLocation(),
                o.locationDescription(),
                toObservationTypeString(o.observationType()),
                toRiskLikelihood(o.observationType()),
                toRiskSeverity(o.observationType()),
                o.actionsTaken(),
                o.resolved(),
                o.submittedAt(),
                null,
                null,
                toEvidenceRefSet(o.uploadedEvidence())
            );
            case ActionCreatedObservation o -> new ObservationEntity(
                o.id(),
                o.status().name(),
                o.createdAt(),
                o.observedAt(),
                o.observerName(),
                o.reportingSubcontractor(),
                o.observation(),
                o.primaryLocation(),
                o.locationDescription(),
                toObservationTypeString(o.observationType()),
                toRiskLikelihood(o.observationType()),
                toRiskSeverity(o.observationType()),
                o.actionsTaken(),
                o.resolved(),
                o.submittedAt(),
                o.actionId(),
                null,
                toEvidenceRefSet(o.uploadedEvidence())
            );
            case ClosedObservation o -> new ObservationEntity(
                o.id(),
                o.status().name(),
                o.createdAt(),
                o.observedAt(),
                o.observerName(),
                o.reportingSubcontractor(),
                o.observation(),
                o.primaryLocation(),
                o.locationDescription(),
                toObservationTypeString(o.observationType()),
                toRiskLikelihood(o.observationType()),
                toRiskSeverity(o.observationType()),
                o.actionsTaken(),
                o.resolved(),
                o.submittedAt(),
                o.actionId(),
                null,
                toEvidenceRefSet(o.uploadedEvidence())
            );
            case CancelledObservation o -> new ObservationEntity(
                o.id(),
                o.status().name(),
                o.createdAt(),
                o.observedAt(),
                o.observerName(),
                o.reportingSubcontractor(),
                o.observation(),
                o.primaryLocation(),
                o.locationDescription(),
                toObservationTypeString(o.observationType()),
                toRiskLikelihood(o.observationType()),
                toRiskSeverity(o.observationType()),
                o.actionsTaken(),
                o.resolved(),
                o.submittedAt(),
                o.actionId(),
                o.cancelledAt(),
                toEvidenceRefSet(o.uploadedEvidence())
            );
        };
    }

    private ObservationType toObservationType(ObservationEntity entity) {
        if (entity.observationType() == null) {
            return null;
        }
        return switch (ObservationTypeEnum.valueOf(entity.observationType())) {
            case POSITIVE -> new PositiveObservationType();
            case NEGATIVE -> new NegativeObservationType(
                new RiskAssessment(
                    Likelihood.valueOf(entity.riskLikelihood()),
                    Severity.valueOf(entity.riskSeverity())
                )
            );
        };
    }

    private String toObservationTypeString(ObservationType type) {
        return type == null ? null : type.type().name();
    }

    private String toRiskLikelihood(ObservationType type) {
        return type instanceof NegativeObservationType(RiskAssessment riskAssessment)
            ? riskAssessment.likelihood().name()
            : null;
    }

    private String toRiskSeverity(ObservationType type) {
        return type instanceof NegativeObservationType(RiskAssessment riskAssessment)
            ? riskAssessment.severity().name()
            : null;
    }

    private Set<UUID> toEvidenceIdSet(Set<EvidenceRef> evidence) {
        if (evidence == null) {
            return null;
        }
        return evidence.stream()
            .map(EvidenceRef::evidenceId)
            .collect(Collectors.toSet());
    }

    private Set<EvidenceRef> toEvidenceRefSet(Set<UUID> evidence) {
        if (evidence == null) {
            return Set.of();
        }
        return evidence.stream()
            .map(EvidenceRef::new)
            .collect(Collectors.toSet());
    }
}
