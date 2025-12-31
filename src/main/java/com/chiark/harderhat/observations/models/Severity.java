package com.chiark.harderhat.observations.models;

public enum Severity {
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
