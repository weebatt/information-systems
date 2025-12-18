package org.example.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class StorageExceptionMapper implements ExceptionMapper<org.example.storage.StorageException> {
    @Override
    public Response toResponse(org.example.storage.StorageException exception) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(java.util.Map.of("error", "Storage error"))
                .build();
    }
}

