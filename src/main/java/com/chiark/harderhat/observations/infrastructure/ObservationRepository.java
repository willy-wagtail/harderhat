package com.chiark.harderhat.observations.infrastructure;

import org.springframework.data.repository.ListCrudRepository;

import java.util.UUID;

interface ObservationRepository extends ListCrudRepository<ObservationEntity, UUID> {

}
