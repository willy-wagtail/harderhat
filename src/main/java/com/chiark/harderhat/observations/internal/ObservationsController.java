package com.chiark.harderhat.observations.internal;

import com.chiark.harderhat.actions.Action;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/observations")
class ObservationsController {

  @GetMapping(path = "", version = "1.0")
  List<Observation> get() {
    return List.of();
  }

  @PostMapping(path = "/creation", version = "1.0")
  DraftObservation createDraft() {
    return new DraftObservation(UUID.randomUUID());
  }

  @GetMapping(path = "/{observationId}", version = "1.0")
  Observation get(@PathVariable UUID observationId) {
    return null;
  }

  @PostMapping(path = "/{observationId}/submission", version = "1.0")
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
        List.of(
            UUID.fromString("660e8400-e29b-41d4-a716-446655440001"),
            UUID.fromString("770e8400-e29b-41d4-a716-446655440002")
        ),
        Instant.parse("2024-01-15T09:15:00Z")
    );
  }

  @PostMapping(path = "/{observationId}/action-creation", version = "1.0")
  UUID createAction(@PathVariable UUID observationId, @RequestBody Action action) {
    return UUID.randomUUID();
  }

  @PostMapping("/{observationId}/closure")
  UUID closeObservation(@PathVariable UUID observationId) {
    return UUID.randomUUID();
  }
}
