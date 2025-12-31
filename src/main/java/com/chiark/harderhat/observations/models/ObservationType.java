package com.chiark.harderhat.observations.models;

public sealed interface ObservationType permits PositiveObservationType, NegativeObservationType {
  ObservationTypeEnum type();
}
