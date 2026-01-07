package com.chiark.harderhat.contractors.models;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record Contractor(
    UUID id,
    String name,
    List<UUID> personIds
) {

  public Contractor addPerson(UUID personId) {
    var updatedPersonIds = new ArrayList<>(personIds);
    updatedPersonIds.add(personId);
    return new Contractor(id, name, updatedPersonIds);
  }

  public Contractor removePerson(UUID personId) {
    var updatedPersonIds = personIds.stream()
        .filter(pid -> !pid.equals(personId))
        .toList();
    return new Contractor(id, name, updatedPersonIds);
  }
}
