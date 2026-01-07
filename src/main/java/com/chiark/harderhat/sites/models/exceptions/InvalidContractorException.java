package com.chiark.harderhat.sites.models.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidContractorException extends RuntimeException {

  public InvalidContractorException(UUID contractorId) {
    super("Contractor does not exist: " + contractorId);
  }
}
