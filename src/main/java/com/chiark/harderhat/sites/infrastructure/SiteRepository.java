package com.chiark.harderhat.sites.infrastructure;

import org.springframework.data.repository.ListCrudRepository;

import java.util.UUID;

interface SiteRepository extends ListCrudRepository<SiteEntity, UUID> {

}