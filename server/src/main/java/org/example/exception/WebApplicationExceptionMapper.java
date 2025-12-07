package org.example.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.HashMap;
import java.util.Map;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {
    @Override
    public Response toResponse(WebApplicationException ex) {
        Response r = ex.getResponse();
        if (r != null && r.getEntity() != null) {
            Object entity = r.getEntity();
            if (entity instanceof String) {
                Map<String, Object> body = new HashMap<>();
                body.put("error", entity);
                return Response.status(r.getStatus())
                        .type(MediaType.APPLICATION_JSON)
                        .entity(body)
                        .build();
            }
            // Assume entity already properly formed (e.g., JSON map)
            return r;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("error", ex.getMessage() == null ? "Bad request" : ex.getMessage());
        int status = (r != null) ? r.getStatus() : Response.Status.BAD_REQUEST.getStatusCode();
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }
}

