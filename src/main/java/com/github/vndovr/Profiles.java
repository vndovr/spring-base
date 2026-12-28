package com.github.vndovr;

/**
 * Names of the Spring profiles. Exactly one of them must be active, because each one brings its own
 * security configuration
 */
public interface Profiles { // NOSONAR
  /**
   * Real security: Keycloak bearer tokens are required (default)
   */
  String STAGING = "staging";

  /**
   * No security: every request is permitted. Never use it for a deployed application
   */
  String TESTING = "testing";
}
