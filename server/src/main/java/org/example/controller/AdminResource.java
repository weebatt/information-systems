package org.example.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.example.cache.CacheStatsToggle;

import java.util.Map;

@Path("/admin")
@Produces(MediaType.APPLICATION_JSON)
public class AdminResource {
    @Inject
    CacheStatsToggle toggle;

    @GET
    @Path("/cache-stats")
    public Map<String, Object> get(@Context SecurityContext sc) {
        if (sc == null || !sc.isUserInRole("ADMIN")) throw new WebApplicationException(Response.Status.FORBIDDEN);
        return Map.of("enabled", toggle.isEnabled());
    }

    @POST
    @Path("/cache-stats")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response set(Map<String, Object> body, @Context SecurityContext sc) {
        if (sc == null || !sc.isUserInRole("ADMIN")) throw new WebApplicationException(Response.Status.FORBIDDEN);
        Object v = body != null ? body.get("enabled") : null;
        boolean enabled = v instanceof Boolean ? (Boolean) v : Boolean.parseBoolean(String.valueOf(v));
        toggle.setEnabled(enabled);
        return Response.ok(Map.of("enabled", toggle.isEnabled())).build();
    }
}
