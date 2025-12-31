package com.chiark.harderhat.observations.domain;

public sealed interface ObservationType permits PositiveObservationType, NegativeObservationType {
  ObservationTypeEnum type();
}
