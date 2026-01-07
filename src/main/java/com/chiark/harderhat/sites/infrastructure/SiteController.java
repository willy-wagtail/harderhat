package com.chiark.harderhat.sites.infrastructure;

import com.chiark.harderhat.sites.SiteService;
import com.chiark.harderhat.sites.models.Site;
import com.chiark.harderhat.sites.models.SiteLocation;
import com.chiark.harderhat.sites.models.exceptions.SiteNotFoundException;
import com.chiark.harderhat.sites.models.requests.CreateSiteLocationRequest;
import com.chiark.harderhat.sites.models.requests.CreateSiteRequest;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/sites")
class SiteController {

  private final SiteService service;

  SiteController(SiteService service) {
    this.service = service;
  }

  @GetMapping("")
  List<Site> getAll(@RequestParam(required = false) @Nullable UUID primaryContractorId) {
    if (primaryContractorId != null) {
      return service.findByPrimaryContractorId(primaryContractorId);
    }
    return service.getAll();
  }

  @GetMapping("/{siteId}")
  Site getById(@PathVariable UUID siteId) {
    return service
        .getById(siteId)
        .orElseThrow(() -> new SiteNotFoundException(siteId));
  }

  @PostMapping("/creation")
  Site create(@RequestBody CreateSiteRequest request) {
    return service.create(request);
  }

  @GetMapping("/{siteId}/locations")
  List<SiteLocation> getLocations(@PathVariable UUID siteId) {
    return service.getLocationsBySiteId(siteId);
  }

  @PostMapping("/{siteId}/locations/creation")
  SiteLocation createNewLocation(@PathVariable UUID siteId, @RequestBody CreateSiteLocationRequest request) {
    return service.createLocation(siteId, request);
  }

  @DeleteMapping("/{siteId}/locations/{locationId}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  void deleteLocation(@PathVariable UUID siteId, @PathVariable UUID locationId) {
    service.deleteLocation(siteId, locationId);
  }
}
