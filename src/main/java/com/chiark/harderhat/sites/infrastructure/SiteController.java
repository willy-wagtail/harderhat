package com.chiark.harderhat.sites.infrastructure;

import com.chiark.harderhat.sites.SitesService;
import com.chiark.harderhat.sites.models.Site;
import com.chiark.harderhat.sites.models.exceptions.SiteNotFoundException;
import com.chiark.harderhat.sites.models.requests.CreateSiteRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/sites")
class SiteController {

  private final SitesService service;

  SiteController(SitesService service) {
    this.service = service;
  }

  @GetMapping("")
  List<Site> getAll() {
    return service.getAll();
  }

  @GetMapping("/{siteId}")
  Site getById(@PathVariable UUID siteId) {
    return service.getById(siteId)
        .orElseThrow(() -> new SiteNotFoundException(siteId));
  }

  @PostMapping("/creation")
  Site create(@RequestBody CreateSiteRequest request) {
    return service.create(request);
  }
}
