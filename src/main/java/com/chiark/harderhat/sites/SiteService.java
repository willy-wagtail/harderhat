package com.chiark.harderhat.sites;

import com.chiark.harderhat.contractors.ContractorService;
import com.chiark.harderhat.sites.infrastructure.SiteDataAdapter;
import com.chiark.harderhat.sites.infrastructure.SiteEntity;
import com.chiark.harderhat.sites.infrastructure.SiteLocationEntity;
import com.chiark.harderhat.sites.infrastructure.SiteMapper;
import com.chiark.harderhat.sites.models.Site;
import com.chiark.harderhat.sites.models.SiteLocation;
import com.chiark.harderhat.sites.models.exceptions.InvalidContractorException;
import com.chiark.harderhat.sites.models.exceptions.SiteNotFoundException;
import com.chiark.harderhat.sites.models.requests.CreateSiteLocationRequest;
import com.chiark.harderhat.sites.models.requests.CreateSiteRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SiteService {

  private final SiteDataAdapter siteAdapter;
  private final SiteMapper siteMapper;
  private final ContractorService contractorService;

  public SiteService(SiteDataAdapter siteAdapter, SiteMapper siteMapper, ContractorService contractorService) {
    this.siteAdapter = siteAdapter;
    this.siteMapper = siteMapper;
    this.contractorService = contractorService;
  }

  public List<Site> getAll() {
    return siteAdapter
        .findAll()
        .stream()
        .map(siteMapper::toDomain)
        .toList();
  }

  public Optional<Site> getById(UUID siteId) {
    return siteAdapter
        .findById(siteId)
        .map(siteMapper::toDomain);
  }

  public Site create(CreateSiteRequest request) {
    requirePrimaryContractor(request.primaryContractorId());

    SiteEntity siteEntity = SiteEntity.builder()
        .name(request.name())
        .primaryContractorId(request.primaryContractorId())
        .build();

    if (request.locations() != null) {
      for (var locationRequest : request.locations()) {
        SiteLocationEntity siteLocationEntity = SiteLocationEntity.builder()
            .name(locationRequest.name())
            .site(siteEntity)
            .build();

        siteEntity.getLocations().add(siteLocationEntity);
      }
    }

    SiteEntity savedSiteEntity = siteAdapter.save(siteEntity);
    return siteMapper.toDomain(savedSiteEntity);
  }

  private void requirePrimaryContractor(UUID primaryContractorId) {
    if (!contractorService.existsById(primaryContractorId)) {
      throw new InvalidContractorException(primaryContractorId);
    }
  }

  public List<SiteLocation> getLocationsBySiteId(UUID siteId) {
    SiteEntity siteEntity = findSiteOrThrow(siteId);
    return siteMapper.toDomain(siteEntity).locations();
  }

  public SiteLocation createLocation(UUID siteId, CreateSiteLocationRequest request) {
    Site site = siteMapper.toDomain(findSiteOrThrow(siteId));

    var existingLocationIds = site
        .locations()
        .stream()
        .map(SiteLocation::id)
        .collect(java.util.stream.Collectors.toSet());

    Site updatedSite = site.createNewLocation(request.name());
    SiteEntity savedEntity = siteAdapter.save(siteMapper.toEntity(updatedSite));
    Site savedSite = siteMapper.toDomain(savedEntity);

    return savedSite
        .locations()
        .stream()
        .filter(loc -> !existingLocationIds.contains(loc.id()))
        .findFirst()
        .orElseThrow();
  }

  public void deleteLocation(UUID siteId, UUID locationId) {
    Site site = siteMapper.toDomain(findSiteOrThrow(siteId));
    Site updatedSite = site.removeLocation(locationId);
    siteAdapter.save(siteMapper.toEntity(updatedSite));
  }

  public List<Site> findByPrimaryContractorId(UUID primaryContractorId) {
    return siteAdapter.findByPrimaryContractorId(primaryContractorId)
        .stream()
        .map(siteMapper::toDomain)
        .toList();
  }

  private SiteEntity findSiteOrThrow(UUID siteId) {
    return siteAdapter
        .findById(siteId)
        .orElseThrow(() -> new SiteNotFoundException(siteId));
  }
}
