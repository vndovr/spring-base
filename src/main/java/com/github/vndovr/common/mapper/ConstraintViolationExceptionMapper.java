package com.github.vndovr.common.mapper;

import javax.validation.ConstraintViolationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import lombok.extern.slf4j.Slf4j;

/**
 * Maps Bean Validation failures (for example a failed {@code @Valid} DTO) to 400 Bad Request with
 * the violation messages in the body.
 *
 * @author Dmitry Ruchko
 */
@Provider
@Slf4j
public class ConstraintViolationExceptionMapper
    implements ExceptionMapper<ConstraintViolationException> {

  @Override
  public Response toResponse(ConstraintViolationException exception) {
    log.error("ConstraintViolation exception: {}", exception.getMessage());
    return Response.status(Response.Status.BAD_REQUEST).entity(exception.getMessage()).build();
  }
}
