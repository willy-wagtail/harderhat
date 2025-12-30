package com.chiark.harderhat.observations.internal;

import com.chiark.harderhat.actions.Action;
import com.chiark.harderhat.observations.*;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/observations")
class ObservationsController {

  @GetMapping("")
  List<Observation> get() {
    return List.of(
        new DraftObservation(UUID.fromString("550e8400-e29b-41d4-a716-446655440001")),
        new PendingTriageObservation(
            UUID.fromString("550e8400-e29b-41d4-a716-446655440002"),
            Instant.parse("2024-01-15T09:00:00Z"),
            Instant.parse("2024-01-15T08:30:00Z"),
            "John Smith",
            "ABC Construction Ltd",
            "Loose scaffolding observed on north side of building",
            "Building A",
            "Third floor, near stairwell",
            new NegativeObservationType(new RiskAssessment(Likelihood.LIKELY, Severity.MAJOR)),
            "Area cordoned off, workers notified",
            false,
            Set.of(UUID.fromString("660e8400-e29b-41d4-a716-446655440001")),
            Instant.parse("2024-01-15T09:15:00Z")
        ),
        new ClosedObservation(
            UUID.fromString("550e8400-e29b-41d4-a716-446655440003"),
            Instant.parse("2024-01-10T10:00:00Z"),
            Instant.parse("2024-01-10T09:00:00Z"),
            "Jane Doe",
            "XYZ Electrical",
            "Exposed wiring near water source",
            "Building B",
            "Basement, utility room",
            new NegativeObservationType(new RiskAssessment(Likelihood.POSSIBLE, Severity.CRITICAL)),
            "Power shut off, area secured",
            true,
            Set.of(),
            Instant.parse("2024-01-10T10:30:00Z"),
            UUID.fromString("770e8400-e29b-41d4-a716-446655440001")
        )
    );
  }

  @PostMapping("/creation")
  DraftObservation createDraft() {
    return new DraftObservation(UUID.randomUUID());
  }

  @GetMapping("/{observationId}")
  Observation get(@PathVariable UUID observationId) {
    return new PendingTriageObservation(
        observationId,
        Instant.parse("2024-01-15T09:00:00Z"),
        Instant.parse("2024-01-15T08:30:00Z"),
        "John Smith",
        "ABC Construction Ltd",
        "Loose scaffolding observed on north side of building",
        "Building A",
        "Third floor, near stairwell",
        new PositiveObservationType(),
        "Area cordoned off, workers notified",
        false,
        Set.of(UUID.fromString("660e8400-e29b-41d4-a716-446655440001")),
        Instant.parse("2024-01-15T09:15:00Z")
    );
  }

  @PostMapping("/{observationId}/draft-submission")
  PendingTriageObservation submitDraft(@PathVariable UUID observationId, @RequestBody SubmissionRequest request) {
    return new PendingTriageObservation(
        UUID.randomUUID(),
        Instant.parse("2024-01-15T09:00:00Z"),
        Instant.parse("2024-01-15T08:30:00Z"),
        "John Smith",
        "ABC Construction Ltd",
        "Loose scaffolding observed on north side of building",
        "Building A",
        "Third floor, near stairwell",
        new PositiveObservationType(),
        "Area cordoned off, workers notified",
        false,
        Set.of(
            UUID.fromString("660e8400-e29b-41d4-a716-446655440001"),
            UUID.fromString("770e8400-e29b-41d4-a716-446655440002")
        ),
        Instant.parse("2024-01-15T09:15:00Z")
    );
  }

  @PostMapping("/{observationId}/action-creation")
  ActionCreatedObservation createAction(@PathVariable UUID observationId, @RequestBody Action action) {
    return new ActionCreatedObservation(
        observationId,
        Instant.parse("2024-01-15T09:00:00Z"),
        Instant.parse("2024-01-15T08:30:00Z"),
        "John Smith",
        "ABC Construction Ltd",
        "Loose scaffolding observed on north side of building",
        "Building A",
        "Third floor, near stairwell",
        new NegativeObservationType(new RiskAssessment(Likelihood.LIKELY, Severity.MAJOR)),
        "Area cordoned off, workers notified",
        false,
        Set.of(UUID.fromString("660e8400-e29b-41d4-a716-446655440001")),
        Instant.parse("2024-01-15T09:15:00Z"),
        UUID.randomUUID()
    );
  }

  @PostMapping("/{observationId}/closure")
  ClosedObservation closeObservation(@PathVariable UUID observationId) {
    return new ClosedObservation(
        observationId,
        Instant.parse("2024-01-15T09:00:00Z"),
        Instant.parse("2024-01-15T08:30:00Z"),
        "John Smith",
        "ABC Construction Ltd",
        "Loose scaffolding observed on north side of building",
        "Building A",
        "Third floor, near stairwell",
        new PositiveObservationType(),
        "Issue resolved successfully",
        true,
        Set.of(),
        Instant.parse("2024-01-15T09:15:00Z"),
        UUID.fromString("770e8400-e29b-41d4-a716-446655440001")
    );
  }

  @PostMapping("/{observationId}/cancellation")
  CancelledObservation cancelObservation(@PathVariable UUID observationId) {
    return new CancelledObservation(
        observationId,
        Instant.parse("2024-01-15T09:00:00Z"),
        Instant.parse("2024-01-15T08:30:00Z"),
        "John Smith",
        "ABC Construction Ltd",
        "Duplicate observation - already reported",
        "Building A",
        "Third floor, near stairwell",
        new PositiveObservationType(),
        null,
        false,
        Set.of(),
        Instant.parse("2024-01-15T09:15:00Z"),
        null,
        Instant.parse("2024-01-15T10:00:00Z")
    );
  }
}
