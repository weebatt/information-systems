package org.example.controller;

import jakarta.enterprise.inject.spi.CDI;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.example.model.ImportJob;
import org.example.repository.ImportRepository;
import org.example.service.ImportService;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import java.io.InputStream;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@Path("/organizations")
@Produces(MediaType.APPLICATION_JSON)
public class ImportResource {

    private String getUserOrUnauthorized(SecurityContext sc) {
        Principal p = sc != null ? sc.getUserPrincipal() : null;
        if (p == null) throw new WebApplicationException(Response.status(Response.Status.UNAUTHORIZED).build());
        return p.getName();
    }

    private boolean isAdmin(SecurityContext sc) { return sc != null && sc.isUserInRole("ADMIN"); }

    @POST
    @Path("/import")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response importJson(MultipartFormDataInput input,
                               @Context SecurityContext securityContext) {
        String user = getUserOrUnauthorized(securityContext);
        if (input == null) throw new WebApplicationException("file is required", 400);
        Map<String, List<InputPart>> map = input.getFormDataMap();
        List<InputPart> parts = map != null ? map.get("file") : null;
        if (parts == null || parts.isEmpty()) throw new WebApplicationException("file is required", 400);
        try (InputStream fileStream = parts.get(0).getBody(InputStream.class, null)) {
            ImportService svc = CDI.current().select(ImportService.class).get();
            ImportJob job = svc.importOrganizations(fileStream, user);
            return Response.status(Response.Status.ACCEPTED).entity(job).build();
        } catch (Exception e) {
            throw new WebApplicationException("Cannot read file: " + e.getMessage(), 400);
        }
    }

    @GET
    @Path("/imports")
    public List<ImportJob> history(@Context SecurityContext securityContext) {
        String user = getUserOrUnauthorized(securityContext);
        ImportRepository repo = CDI.current().select(ImportRepository.class).get();
        if (isAdmin(securityContext)) return repo.listAll();
        return repo.listByUser(user);
    }

    @GET
    @Path("/imports/{id}")
    public Response get(@PathParam("id") Long id, @Context SecurityContext securityContext) {
        String user = getUserOrUnauthorized(securityContext);
        ImportRepository repo = CDI.current().select(ImportRepository.class).get();
        ImportJob job = repo.find(id);
        if (job == null) return Response.status(Response.Status.NOT_FOUND).build();
        if (!isAdmin(securityContext) && !user.equals(job.getUsername())) return Response.status(Response.Status.FORBIDDEN).build();
        return Response.ok(job).build();
    }
}
