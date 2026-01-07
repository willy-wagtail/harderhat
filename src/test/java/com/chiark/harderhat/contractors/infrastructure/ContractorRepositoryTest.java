package com.chiark.harderhat.contractors.infrastructure;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ContractorRepositoryTest {

  @Autowired
  ContractorRepository repository;

  @Test
  void save_findAll_findById_existsById() {
    ContractorEntity entity = ContractorEntity.builder()
        .name("ABC Construction")
        .build();

    // save
    ContractorEntity savedEntity = repository.save(entity);

    assertThat(savedEntity.getId()).isNotNull();
    assertThat(savedEntity.getName()).isEqualTo("ABC Construction");
    assertThat(savedEntity.getPersonIds()).isEmpty();

    // findAll
    List<ContractorEntity> findAllResult = repository.findAll();

    assertThat(findAllResult)
        .hasSize(1)
        .first()
        .isEqualTo(savedEntity);

    // findById
    ContractorEntity findByIdResult = repository.findById(savedEntity.getId()).orElse(null);

    assertThat(findByIdResult).isEqualTo(savedEntity);

    // existsById
    assertThat(repository.existsById(savedEntity.getId())).isTrue();
    assertThat(repository.existsById(UUID.randomUUID())).isFalse();
  }

  @Test
  void save_withPersonIds_persistsElementCollection() {
    UUID personId1 = UUID.randomUUID();
    UUID personId2 = UUID.randomUUID();

    ContractorEntity entity = ContractorEntity.builder()
        .name("XYZ Builders")
        .personIds(new ArrayList<>(List.of(personId1, personId2)))
        .build();

    ContractorEntity savedEntity = repository.save(entity);

    assertThat(savedEntity.getId()).isNotNull();
    assertThat(savedEntity.getPersonIds())
        .hasSize(2)
        .containsExactlyInAnyOrder(personId1, personId2);

    // reload from DB to confirm persistence
    ContractorEntity reloadedEntity = repository.findById(savedEntity.getId()).orElseThrow();
    assertThat(reloadedEntity.getPersonIds())
        .hasSize(2)
        .containsExactlyInAnyOrder(personId1, personId2);
  }

  @Test
  void save_updatePersonIds_persistsChanges() {
    UUID personId1 = UUID.randomUUID();
    UUID personId2 = UUID.randomUUID();

    ContractorEntity entity = ContractorEntity.builder()
        .name("Contractor With Staff")
        .personIds(new ArrayList<>(List.of(personId1)))
        .build();

    ContractorEntity savedEntity = repository.save(entity);
    assertThat(savedEntity.getPersonIds()).hasSize(1);

    // add another person
    savedEntity.getPersonIds().add(personId2);
    ContractorEntity updatedEntity = repository.save(savedEntity);

    assertThat(updatedEntity.getPersonIds())
        .hasSize(2)
        .containsExactlyInAnyOrder(personId1, personId2);

    // remove a person
    updatedEntity.getPersonIds().remove(personId1);
    ContractorEntity finalEntity = repository.save(updatedEntity);

    assertThat(finalEntity.getPersonIds())
        .hasSize(1)
        .containsExactly(personId2);

    // reload from DB to confirm
    ContractorEntity reloadedEntity = repository.findById(savedEntity.getId()).orElseThrow();
    assertThat(reloadedEntity.getPersonIds())
        .hasSize(1)
        .containsExactly(personId2);
  }
}
