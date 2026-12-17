package com.dev.fal_traceability.domain;

public enum Station {
  STRUCTURE,
  ENGINE,
  AVIONICS,
  FINAL_TESTS;

  public Station next() {
    int nextIndex = ordinal() + 1;
    return nextIndex < values().length ? values()[nextIndex] : null;
  }
}
