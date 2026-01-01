package com.chiark.harderhat.observations.models.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.CONFLICT)
public class InvalidObservationStateException extends RuntimeException {

  public InvalidObservationStateException(UUID observationId, String currentStatus, String expectedStatus) {
    super("Observation " + observationId + " is in state " + currentStatus + ", expected " + expectedStatus);
  }
}
