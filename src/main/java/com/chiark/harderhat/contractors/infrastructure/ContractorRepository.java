package com.chiark.harderhat.contractors.infrastructure;

import org.springframework.data.repository.ListCrudRepository;

import java.util.UUID;

interface ContractorRepository extends ListCrudRepository<ContractorEntity, UUID> {
}
