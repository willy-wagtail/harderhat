package com.chiark.harderhat.observations.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PositiveObservationType() implements ObservationType {

  @Override
  @JsonProperty
  public ObservationTypeEnum type() {
    return ObservationTypeEnum.POSITIVE;
  }
}
