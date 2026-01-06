package com.chiark.harderhat.sites.infrastructure;

import com.chiark.harderhat.sites.models.Site;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class SiteMapper {

  public Site toDomain(SiteEntity entity) {
    return new Site(
        entity.getId(),
        entity.getName(),
        entity.getSiteLocationIds() != null ? entity.getSiteLocationIds() : new ArrayList<>(),
        entity.getPrimaryContractorId()
    );
  }

  public SiteEntity toEntity(Site site) {
    return SiteEntity.builder()
        .id(site.id())
        .name(site.name())
        .siteLocationIds(site.siteLocationIds())
        .primaryContractorId(site.primaryContractorId())
        .build();
  }
}
