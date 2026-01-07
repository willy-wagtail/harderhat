package com.chiark.harderhat.sites.infrastructure;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.UUID;

interface SiteRepository extends ListCrudRepository<SiteEntity, UUID> {

  List<SiteEntity> findByPrimaryContractorId(UUID primaryContractorId);
}