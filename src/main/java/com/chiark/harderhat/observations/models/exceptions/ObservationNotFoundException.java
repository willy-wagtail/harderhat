package com.chiark.harderhat.observations.models.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ObservationNotFoundException extends RuntimeException {

  public ObservationNotFoundException(UUID observationId) {
    super("Observation not found: " + observationId);
  }
}
