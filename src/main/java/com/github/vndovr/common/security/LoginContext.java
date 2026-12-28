package com.github.vndovr.common.security;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;
import org.keycloak.KeycloakSecurityContext;
import org.keycloak.adapters.springsecurity.token.KeycloakAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Reads information about the current user from the Keycloak token of the current request
 *
 * @author Vladimir Radchuk
 */
@Component
public class LoginContext {

  /**
   * Returns the login ({@code preferred_username}) of the user, or a placeholder without a token
   */
  public String getUserId() {
    return Optional.ofNullable(keycloakSecurityContext())
        .map(keycloakSecurityContext -> keycloakSecurityContext.getToken().getPreferredUsername())
        .orElse("anonymouse");
  }

  /**
   * Returns the realm roles of the user; client roles are not included
   */
  public Set<String> getRoles() {
    return Optional.ofNullable(keycloakSecurityContext()).map(
        keycloakSecurityContext -> keycloakSecurityContext.getToken().getRealmAccess().getRoles())
        .orElse(Collections.emptySet());
  }

  /**
   * Returns the groups of the user. Needs a "groups" claim, which Keycloak adds only when a group
   * membership mapper is configured for the client
   */
  @SuppressWarnings("unchecked")
  public Set<String> getGroups() {
    return Optional.ofNullable(keycloakSecurityContext())
        .map(keycloakSecurityContext -> (Set<String>) new HashSet<String>(
            (ArrayList<String>) keycloakSecurityContext.getToken().getOtherClaims()
                .getOrDefault("groups", Collections.emptySet())))
        .orElse(Collections.emptySet());
  }

  /**
   * Checks if the user has at least one of the given roles
   */
  public boolean hasRole(String... roles) {
    Set<String> userRoles = getRoles();
    for (String role : roles) {
      if (userRoles.contains(role)) {
        return true;
      }
    }
    return false;
  }

  /**
   * Returns the full name of the user
   */
  public String getName() {
    return Optional.ofNullable(keycloakSecurityContext())
        .map(keycloakSecurityContext -> keycloakSecurityContext.getToken().getName()).orElse("");
  }

  /**
   * Returns the user email
   */
  public String getUserEmail() {
    return Optional.ofNullable(keycloakSecurityContext())
        .map(keycloakSecurityContext -> keycloakSecurityContext.getToken().getEmail()).orElse("");
  }

  /**
   * Returns the first name of the user
   */
  public String getFirstName() {
    return Optional.ofNullable(keycloakSecurityContext())
        .map(keycloakSecurityContext -> keycloakSecurityContext.getToken().getGivenName())
        .orElse("");
  }

  /**
   * Returns the last name of the user
   */
  public String getLastName() {
    return Optional.ofNullable(keycloakSecurityContext())
        .map(keycloakSecurityContext -> keycloakSecurityContext.getToken().getFamilyName())
        .orElse("");
  }

  /**
   * Returns the Keycloak security context, or null if the request has no Keycloak token
   */
  public KeycloakSecurityContext keycloakSecurityContext() {
    HttpServletRequest request =
        ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    return request.getUserPrincipal() instanceof KeycloakAuthenticationToken
        ? (KeycloakSecurityContext) ((KeycloakAuthenticationToken) request.getUserPrincipal())
            .getCredentials()
        : null;
  }
}
