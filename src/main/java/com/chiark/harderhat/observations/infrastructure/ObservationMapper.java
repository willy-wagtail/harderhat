package com.chiark.harderhat.observations.infrastructure;

import com.chiark.harderhat.observations.models.*;
import org.springframework.stereotype.Component;

@Component
public class ObservationMapper {

  public Observation toDomain(ObservationEntity entity) {
    return switch (ObservationStatus.valueOf(entity.getStatus())) {
      case DRAFT -> new DraftObservation(
          entity.getId(),
          entity.getCreatedAt(),
          entity.getObservedAt(),
          entity.getObserverName(),
          entity.getReportingSubcontractor(),
          entity.getObservation(),
          entity.getPrimaryLocation(),
          entity.getLocationDescription(),
          toObservationType(entity),
          entity.getActionsTaken(),
          entity.getResolved(),
          entity.getEvidence()
      );

      case PENDING_TRIAGE -> new PendingTriageObservation(
          entity.getId(),
          entity.getCreatedAt(),
          entity.getObservedAt(),
          entity.getObserverName(),
          entity.getReportingSubcontractor(),
          entity.getObservation(),
          entity.getPrimaryLocation(),
          entity.getLocationDescription(),
          toObservationType(entity),
          entity.getActionsTaken(),
          entity.getResolved(),
          entity.getEvidence(),
          entity.getSubmittedAt()
      );

      case ACTION_CREATED -> new ActionCreatedObservation(
          entity.getId(),
          entity.getCreatedAt(),
          entity.getObservedAt(),
          entity.getObserverName(),
          entity.getReportingSubcontractor(),
          entity.getObservation(),
          entity.getPrimaryLocation(),
          entity.getLocationDescription(),
          toObservationType(entity),
          entity.getActionsTaken(),
          entity.getResolved(),
          entity.getEvidence(),
          entity.getSubmittedAt(),
          entity.getActionId()
      );

      case CLOSED -> new ClosedObservation(
          entity.getId(),
          entity.getCreatedAt(),
          entity.getObservedAt(),
          entity.getObserverName(),
          entity.getReportingSubcontractor(),
          entity.getObservation(),
          entity.getPrimaryLocation(),
          entity.getLocationDescription(),
          toObservationType(entity),
          entity.getActionsTaken(),
          entity.getResolved(),
          entity.getEvidence(),
          entity.getSubmittedAt(),
          entity.getActionId()
      );

      case ALREADY_RESOLVED -> new ResolvedObservation(
          entity.getId(),
          entity.getCreatedAt(),
          entity.getObservedAt(),
          entity.getObserverName(),
          entity.getReportingSubcontractor(),
          entity.getObservation(),
          entity.getPrimaryLocation(),
          entity.getLocationDescription(),
          toObservationType(entity),
          entity.getActionsTaken(),
          entity.getEvidence(),
          entity.getSubmittedAt()
      );

      case CANCELLED -> new CancelledObservation(
          entity.getId(),
          entity.getCreatedAt(),
          entity.getObservedAt(),
          entity.getObserverName(),
          entity.getReportingSubcontractor(),
          entity.getObservation(),
          entity.getPrimaryLocation(),
          entity.getLocationDescription(),
          toObservationType(entity),
          entity.getActionsTaken(),
          entity.getResolved(),
          entity.getEvidence(),
          entity.getSubmittedAt(),
          entity.getActionId(),
          entity.getCancelledAt()
      );
    };
  }

  public ObservationEntity toEntity(Observation o) {
    var builder = ObservationEntity.builder()
        .id(o.id())
        .status(o.status().name())
        .createdAt(o.createdAt())
        .observedAt(o.observedAt())
        .observerName(o.observerName())
        .reportingSubcontractor(o.reportingSubcontractor())
        .observation(o.observation())
        .primaryLocation(o.primaryLocation())
        .locationDescription(o.locationDescription())
        .observationType(toObservationTypeString(o.observationType()))
        .riskLikelihood(toRiskLikelihood(o.observationType()))
        .riskSeverity(toRiskSeverity(o.observationType()))
        .actionsTaken(o.actionsTaken())
        .resolved(o.resolved())
        .evidence(o.uploadedEvidence());

    return switch (o) {
      case DraftObservation _ -> builder.build();

      case PendingTriageObservation p -> builder
          .submittedAt(p.submittedAt())
          .build();

      case ResolvedObservation r -> builder
          .submittedAt(r.submittedAt())
          .build();

      case ActionCreatedObservation a -> builder
          .submittedAt(a.submittedAt())
          .actionId(a.actionId())
          .build();

      case ClosedObservation c -> builder
          .submittedAt(c.submittedAt())
          .actionId(c.actionId())
          .build();

      case CancelledObservation x -> builder
          .submittedAt(x.submittedAt())
          .actionId(x.actionId())
          .cancelledAt(x.cancelledAt())
          .build();
    };
  }

  private ObservationType toObservationType(ObservationEntity entity) {
    if (entity.getObservationType() == null) {
      return null;
    }
    return switch (ObservationTypeEnum.valueOf(entity.getObservationType())) {
      case POSITIVE -> new PositiveObservationType();

      case NEGATIVE -> new NegativeObservationType(
          new RiskAssessment(
              Likelihood.valueOf(entity.getRiskLikelihood()),
              Severity.valueOf(entity.getRiskSeverity())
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
}
