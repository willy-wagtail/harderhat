package com.chiark.harderhat.observations.internal;

import com.fasterxml.jackson.annotation.JsonProperty;

enum Severity {
  INSIGNIFICANT(1),
  MINOR(2),
  MODERATE(3),
  MAJOR(4),
  CRITICAL(5);

  private final int value;

  Severity(int value) {
    this.value = value;
  }

  public int value() {
    return value;
  }
}

enum Likelihood {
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

record RiskAssessment(Likelihood likelihood, Severity severity) {

  int score() {
    return likelihood.value() * severity.value();
  }
}
