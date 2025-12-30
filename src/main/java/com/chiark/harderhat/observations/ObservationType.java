package com.chiark.harderhat.observations;

public sealed interface ObservationType permits PositiveObservationType, NegativeObservationType {
  ObservationTypeEnum type();
}
