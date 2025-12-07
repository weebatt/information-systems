package org.example.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/openapi")
public class OpenApiResource {
    @GET
    @Produces({"application/openapi+yaml", "application/yaml", MediaType.TEXT_PLAIN})
    public Response getSpec() {
        try (var is = Thread.currentThread().getContextClassLoader().getResourceAsStream("openapi.yaml")) {
            if (is == null) return Response.status(Response.Status.NOT_FOUND).entity("openapi.yaml not found").build();
            String yaml = new String(is.readAllBytes());
            return Response.ok(yaml).type("application/openapi+yaml").build();
        } catch (Exception e) {
            return Response.serverError().entity("Failed to load OpenAPI: " + e.getMessage()).type(MediaType.TEXT_PLAIN).build();
        }
    }
}

