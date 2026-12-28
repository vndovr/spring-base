package com.github.vndovr.common.mapper;

import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;

/**
 * Passes the status and body of a failed downstream (Feign) call through to the client.
 *
 * @author Dmitry Ruchko
 */
@Provider
@Slf4j
public class FeignExceptionMapper implements ExceptionMapper<FeignException> {

  @Override
  public Response toResponse(FeignException exception) {
    log.error("ConstraintViolation exception: {}", exception.getMessage());
    return Response.status(exception.status()).entity(exception.contentUTF8()).build();
  }
}
