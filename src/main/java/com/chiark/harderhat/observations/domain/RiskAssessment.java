package com.chiark.harderhat.observations.domain;

public record RiskAssessment(Likelihood likelihood, Severity severity) {

  public int score() {
    return likelihood.value() * severity.value();
  }
}
