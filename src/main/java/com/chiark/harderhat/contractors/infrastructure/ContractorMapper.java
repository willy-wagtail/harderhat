package com.chiark.harderhat.contractors.infrastructure;

import com.chiark.harderhat.contractors.models.Contractor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ContractorMapper {

  public Contractor toDomain(ContractorEntity entity) {
    var personIds = entity.getPersonIds() != null
        ? new ArrayList<>(entity.getPersonIds())
        : new ArrayList<java.util.UUID>();

    return new Contractor(
        entity.getId(),
        entity.getName(),
        personIds
    );
  }

  public ContractorEntity toEntity(Contractor contractor) {
    return ContractorEntity.builder()
        .id(contractor.id())
        .name(contractor.name())
        .personIds(new ArrayList<>(contractor.personIds()))
        .build();
  }
}
