package com.chiark.harderhat.sites.models;

import java.util.List;
import java.util.UUID;

public record Site(
    UUID id,
    String name,
    List<UUID> siteLocationIds,
    UUID primaryContractorId
) {
}
