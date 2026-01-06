package com.chiark.harderhat.sites.models;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public record Site(
    UUID id,
    String name,
    List<SiteLocation> locations,
    UUID primaryContractorId
) {

  public Site createNewLocation(String locationName) {
    var newLocation = new SiteLocation(null, locationName);

    var updatedLocations = new ArrayList<>(locations);
    updatedLocations.add(newLocation);

    return new Site(id, name, updatedLocations, primaryContractorId);
  }

  public Site removeLocation(UUID locationId) {
    var updatedLocations = locations.stream()
        .filter(loc -> !locationId.equals(loc.id()))
        .toList();

    return new Site(id, name, updatedLocations, primaryContractorId);
  }
}
