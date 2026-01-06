package com.chiark.harderhat.sites.models.requests;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public record CreateSiteRequest(
    String name,
    UUID primaryContractorId,
    @Nullable List<CreateSiteLocationRequest> locations
) {
}
