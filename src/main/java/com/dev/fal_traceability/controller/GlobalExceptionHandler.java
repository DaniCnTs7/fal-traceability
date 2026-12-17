package com.dev.fal_traceability.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<Map<String, Object>> handle(ResponseStatusException ex) {
    log.warn("Request rejected: {} - {}", ex.getStatusCode(), ex.getReason());
    return ResponseEntity.status(ex.getStatusCode())
        .body(Map.of(
            "status", ex.getStatusCode().value(),
            "message", ex.getReason() != null ? ex.getReason() : "Error"));
  }
}