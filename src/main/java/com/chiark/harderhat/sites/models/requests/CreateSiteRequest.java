package com.chiark.harderhat.sites.models.requests;

import java.util.List;
import java.util.UUID;

public record CreateSiteRequest(
    String name,
    List<UUID> siteLocationIds,
    UUID primaryContractorId
) {
}
