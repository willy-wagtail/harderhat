package com.chiark.harderhat.sites.models.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class SiteNotFoundException extends RuntimeException {

  public SiteNotFoundException(UUID siteId) {
    super("Site not found: " + siteId);
  }
}