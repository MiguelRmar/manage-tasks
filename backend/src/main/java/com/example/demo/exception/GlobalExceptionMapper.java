package com.example.demo.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof com.example.demo.exception.ResourceNotFoundException) {
            return Response.status(Response.Status.NOT_FOUND)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse("Resource Not Found", exception.getMessage()))
                    .build();
        }

        if (exception instanceof jakarta.validation.ConstraintViolationException) {
            jakarta.validation.ConstraintViolationException violationException = (jakarta.validation.ConstraintViolationException) exception;
            StringBuilder message = new StringBuilder();
            violationException.getConstraintViolations().forEach(violation -> {
                message.append(violation.getPropertyPath()).append(": ").append(violation.getMessage()).append("; ");
            });
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse("Validation Error", message.toString()))
                    .build();
        }

        if (exception instanceof jakarta.ws.rs.WebApplicationException) {
            jakarta.ws.rs.WebApplicationException webEx = (jakarta.ws.rs.WebApplicationException) exception;
            return Response.status(webEx.getResponse().getStatus())
                    .type(MediaType.APPLICATION_JSON)
                    .entity(new ErrorResponse(webEx.getMessage(), "HTTP " + webEx.getResponse().getStatus()))
                    .build();
        }

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse("Internal Server Error",
                        exception.getMessage() + " [" + exception.getClass().getName() + "]"))
                .build();
    }

    @Getter
    @RequiredArgsConstructor
    static class ErrorResponse {
        private final String error;
        private final String message;
    }
}
