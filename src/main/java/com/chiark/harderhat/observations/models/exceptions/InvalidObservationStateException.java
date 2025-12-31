package com.chiark.harderhat.observations.models.exceptions;

import java.util.UUID;

public class InvalidObservationStateException extends RuntimeException {

  public InvalidObservationStateException(UUID observationId, String currentStatus, String expectedStatus) {
    super("Observation " + observationId + " is in state " + currentStatus + ", expected " + expectedStatus);
  }
}
