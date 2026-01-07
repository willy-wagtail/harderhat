package com.chiark.harderhat.contractors.models.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ContractorNotFoundException extends RuntimeException {

  public ContractorNotFoundException(UUID contractorId) {
    super("Contractor not found: " + contractorId);
  }
}
