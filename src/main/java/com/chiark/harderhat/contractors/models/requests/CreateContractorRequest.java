package com.chiark.harderhat.contractors.models.requests;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public record CreateContractorRequest(
    String name,
    @Nullable List<UUID> personIds
) {
}
