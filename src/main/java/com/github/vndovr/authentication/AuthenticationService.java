package com.github.vndovr.authentication;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Form;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import org.keycloak.OAuth2Constants;
import org.keycloak.constants.ServiceUrlConstants;
import org.keycloak.representations.AccessTokenResponse;
import org.springframework.stereotype.Service;
import com.github.vndovr.common.security.KeyCloakSecuritySettings;
import lombok.AllArgsConstructor;

/**
 * Talks to the Keycloak token endpoint on behalf of the client application, so the client secret
 * never leaves the server
 *
 * @author Vladimir Radchuk
 */
@Service
@AllArgsConstructor
class AuthenticationService {

  private KeyCloakSecuritySettings keyCloakSecuritySettings;

  private Client client;

  /**
   * Logs the user in with the OAuth 2.0 password grant
   */
  public LoginResponseDto login(LoginRequestDto dto) {
    Form form = new Form();
    form.param(OAuth2Constants.GRANT_TYPE, OAuth2Constants.PASSWORD);
    form.param(OAuth2Constants.CLIENT_ID, keyCloakSecuritySettings.getKeycloakClient());
    form.param(OAuth2Constants.CLIENT_SECRET, keyCloakSecuritySettings.getKeycloakSecret());
    form.param(OAuth2Constants.USERNAME, dto.getLogin());
    form.param(OAuth2Constants.PASSWORD, dto.getPassword());
    WebTarget target = client.target(keyCloakSecuritySettings.getKeycloakUrl())
        .path(ServiceUrlConstants.TOKEN_PATH)
        .resolveTemplate("realm-name", keyCloakSecuritySettings.getKeycloakRealm());
    Invocation.Builder builder = target.request();
    AccessTokenResponse response =
        builder.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED)
            .post(Entity.form(form), AccessTokenResponse.class);
    return new LoginResponseDto(response.getToken(), response.getRefreshToken());
  }

  /**
   * Exchanges a refresh token for a new pair of tokens
   */
  public LoginResponseDto refresh(String token) {
    Form form = new Form();
    form.param(OAuth2Constants.GRANT_TYPE, OAuth2Constants.REFRESH_TOKEN);
    form.param(OAuth2Constants.CLIENT_ID, keyCloakSecuritySettings.getKeycloakClient());
    form.param(OAuth2Constants.CLIENT_SECRET, keyCloakSecuritySettings.getKeycloakSecret());
    form.param(OAuth2Constants.REFRESH_TOKEN, token);
    WebTarget target = client.target(keyCloakSecuritySettings.getKeycloakUrl())
        .path(ServiceUrlConstants.TOKEN_PATH)
        .resolveTemplate("realm-name", keyCloakSecuritySettings.getKeycloakRealm());
    Invocation.Builder builder = target.request();
    AccessTokenResponse response =
        builder.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED)
            .post(Entity.form(form), AccessTokenResponse.class);
    return new LoginResponseDto(response.getToken(), response.getRefreshToken());
  }

  /**
   * Ends the Keycloak session the given refresh token belongs to
   */
  public void logout(String token) {
    Form form = new Form();
    form.param(OAuth2Constants.GRANT_TYPE, OAuth2Constants.REFRESH_TOKEN);
    form.param(OAuth2Constants.CLIENT_ID, keyCloakSecuritySettings.getKeycloakClient());
    form.param(OAuth2Constants.CLIENT_SECRET, keyCloakSecuritySettings.getKeycloakSecret());
    form.param(OAuth2Constants.REFRESH_TOKEN, token);
    WebTarget target = client.target(keyCloakSecuritySettings.getKeycloakUrl())
        .path(ServiceUrlConstants.TOKEN_SERVICE_LOGOUT_PATH)
        .resolveTemplate("realm-name", keyCloakSecuritySettings.getKeycloakRealm());
    Invocation.Builder builder = target.request();
    builder.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED)
        .post(Entity.form(form));
  }
}
