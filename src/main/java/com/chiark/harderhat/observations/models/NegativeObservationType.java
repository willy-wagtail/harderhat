package com.chiark.harderhat.observations.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public record NegativeObservationType(RiskAssessment riskAssessment) implements ObservationType {

  @Override
  @JsonProperty
  public ObservationTypeEnum type() {
    return ObservationTypeEnum.NEGATIVE;
  }
}
