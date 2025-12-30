package com.chiark.harderhat.observations.internal;

import com.fasterxml.jackson.annotation.JsonProperty;

enum ObservationTypeEnum {
  POSITIVE,
  NEGATIVE
}

sealed interface ObservationType permits PositiveObservationType, NegativeObservationType {
  ObservationTypeEnum type();
}

record PositiveObservationType() implements ObservationType {

  @Override
  @JsonProperty
  public ObservationTypeEnum type() {
    return ObservationTypeEnum.POSITIVE;
  }
}

record NegativeObservationType(RiskAssessment riskAssessment) implements ObservationType {

  @Override
  @JsonProperty
  public ObservationTypeEnum type() {
    return ObservationTypeEnum.NEGATIVE;
  }
}