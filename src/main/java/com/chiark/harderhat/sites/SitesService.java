package com.chiark.harderhat.sites;

import com.chiark.harderhat.sites.infrastructure.SiteDataAdapter;
import com.chiark.harderhat.sites.infrastructure.SiteEntity;
import com.chiark.harderhat.sites.infrastructure.SiteMapper;
import com.chiark.harderhat.sites.models.Site;
import com.chiark.harderhat.sites.models.requests.CreateSiteRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SitesService {

    private final SiteDataAdapter adapter;
    private final SiteMapper mapper;

    public SitesService(SiteDataAdapter adapter, SiteMapper mapper) {
        this.adapter = adapter;
        this.mapper = mapper;
    }

    public List<Site> getAll() {
        return adapter
            .findAll()
            .stream()
            .map(mapper::toDomain)
            .toList();
    }

    public Optional<Site> getById(UUID siteId) {
        return adapter.findById(siteId).map(mapper::toDomain);
    }

    public Site create(CreateSiteRequest request) {
        SiteEntity entity = SiteEntity.builder()
            .name(request.name())
            .siteLocationIds(request.siteLocationIds())
            .primaryContractorId(request.primaryContractorId())
            .build();

        SiteEntity saved = adapter.save(entity);
        return mapper.toDomain(saved);
    }
}