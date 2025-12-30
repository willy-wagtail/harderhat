package com.chiark.harderhat.observations.internal;

import java.util.UUID;

sealed interface Request permits SubmissionRequest, ActionCreationRequest {

}

record SubmissionRequest(
    UUID id
) implements Request {
}

record ActionCreationRequest() implements Request {

}