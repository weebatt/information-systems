package org.example.exception;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {
    private static final java.util.logging.Logger LOG = java.util.logging.Logger.getLogger(PersistenceExceptionMapper.class.getName());
    @Override
    public Response toResponse(PersistenceException exception) {
        // Log the full exception to aid debugging 500s from DB/ORM
        LOG.log(java.util.logging.Level.SEVERE, "Persistence exception", exception);
        String msg = exception.getMessage();
        if (msg != null && (msg.toLowerCase().contains("constraint") || msg.toLowerCase().contains("foreign"))) {
            return Response.status(Response.Status.CONFLICT).type(MediaType.TEXT_PLAIN).entity("Delete failed due to related data or constraint violation").build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).type(MediaType.TEXT_PLAIN).entity(msg == null ? "Persistence error" : msg).build();
    }
}
