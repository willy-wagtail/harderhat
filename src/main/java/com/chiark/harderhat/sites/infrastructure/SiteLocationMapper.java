package com.chiark.harderhat.sites.infrastructure;

import com.chiark.harderhat.sites.models.SiteLocation;
import org.springframework.stereotype.Component;

@Component
public class SiteLocationMapper {

  public SiteLocation toDomain(SiteLocationEntity entity) {
    return new SiteLocation(
        entity.getId(),
        entity.getName()
    );
  }

  public SiteLocationEntity toEntity(SiteLocation location, SiteEntity site) {
    return SiteLocationEntity.builder()
        .id(location.id())
        .name(location.name())
        .site(site)
        .build();
  }
}
