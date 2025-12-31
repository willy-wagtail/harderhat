package com.chiark.harderhat.observations.infrastructure;

import com.chiark.harderhat.observations.ObservationService;
import com.chiark.harderhat.observations.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/observations")
class ObservationController {

  private final ObservationService service;

  ObservationController(ObservationService service) {
    this.service = service;
  }

  @GetMapping("")
  List<Observation> getAll() {
    return service.getAll();
  }

  @GetMapping("/{observationId}")
  Observation getById(@PathVariable UUID observationId) {
    return service.getById(observationId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  }

  @PostMapping("/creation")
  DraftObservation createDraft(@RequestBody CreateDraftObservationRequest request) {
    return service.createDraft(request.siteId());
  }

  @PostMapping("/{observationId}/submission")
  PendingTriageObservation submitDraft(@PathVariable UUID observationId, @RequestBody SubmitObservationRequest request) {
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

  @PostMapping("/{observationId}/actions/creation")
  ActionCreatedObservation createAction(@PathVariable UUID observationId, @RequestBody CreateObservationActionRequest request) {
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
