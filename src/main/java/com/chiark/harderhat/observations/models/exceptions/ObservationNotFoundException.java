package com.chiark.harderhat.observations.models.exceptions;

import java.util.UUID;

public class ObservationNotFoundException extends RuntimeException {

  public ObservationNotFoundException(UUID observationId) {
    super("Observation not found: " + observationId);
  }
}
