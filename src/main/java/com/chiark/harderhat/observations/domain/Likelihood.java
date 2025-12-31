package com.chiark.harderhat.observations.domain;

public enum Likelihood {
  RARE(1),
  UNLIKELY(2),
  POSSIBLE(3),
  LIKELY(4),
  ALMOST_CERTAIN(5);

  private final int value;

  Likelihood(int value) {
    this.value = value;
  }

  public int value() {
    return value;
  }
}
