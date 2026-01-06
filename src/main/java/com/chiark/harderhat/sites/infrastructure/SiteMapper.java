package com.chiark.harderhat.sites.infrastructure;

import com.chiark.harderhat.sites.models.Site;
import com.chiark.harderhat.sites.models.SiteLocation;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class SiteMapper {

  private final SiteLocationMapper locationMapper;

  public SiteMapper(SiteLocationMapper locationMapper) {
    this.locationMapper = locationMapper;
  }

  public Site toDomain(SiteEntity entity) {
    var locations = entity.getLocations() != null
        ? entity.getLocations().stream().map(locationMapper::toDomain).toList()
        : new ArrayList<SiteLocation>();

    return new Site(
        entity.getId(),
        entity.getName(),
        locations,
        entity.getPrimaryContractorId()
    );
  }

  public SiteEntity toEntity(Site site) {
    SiteEntity siteEntity = SiteEntity.builder()
        .id(site.id())
        .name(site.name())
        .primaryContractorId(site.primaryContractorId())
        .build();

    for (var location : site.locations()) {
      SiteLocationEntity locationEntity = locationMapper.toEntity(location, siteEntity);
      siteEntity.getLocations().add(locationEntity);
    }

    return siteEntity;
  }
}
