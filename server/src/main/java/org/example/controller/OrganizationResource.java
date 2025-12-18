package org.example.controller;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.example.model.Organization;
import org.example.model.Address;
import jakarta.ws.rs.sse.Sse;
import jakarta.ws.rs.sse.SseEventSink;
import jakarta.ws.rs.core.SecurityContext;
import org.example.service.OrganizationService;
import org.example.sse.EventBroadcaster;
// removed unused imports related to multipart/upload and import service

import java.io.InputStream;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@Path("/organizations")
@ApplicationScoped
@Produces(MediaType.APPLICATION_JSON)
public class OrganizationResource {
    @Context
    Sse sse;

    @POST
    public Response create(@Valid Organization o) {
        OrganizationService service = CDI.current().select(OrganizationService.class).get();
        Organization r = service.create(o);
        try {
            EventBroadcaster broadcaster = CDI.current().select(EventBroadcaster.class).get();
            if (broadcaster != null) {
                broadcaster.broadcast(sse.newEventBuilder().name("created").data(String.class, "org:" + r.getId()).build());
            }
        } catch (Exception ignored) {}
        return Response.status(Response.Status.CREATED).entity(r).build();
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
    OrganizationService service = CDI.current().select(OrganizationService.class).get();
    Organization o = service.get(id);
        if (o == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(o).build();
    }

    @PUT
    public Response update(@Valid Organization o) {
        OrganizationService service = CDI.current().select(OrganizationService.class).get();
        Organization r = service.updateExisting(o);
        try {
            EventBroadcaster broadcaster = CDI.current().select(EventBroadcaster.class).get();
            if (broadcaster != null) {
                broadcaster.broadcast(sse.newEventBuilder().name("updated").data(String.class, "org:" + r.getId()).build());
            }
        } catch (Exception ignored) {}
        return Response.ok(r).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        OrganizationService service = CDI.current().select(OrganizationService.class).get();
        service.delete(id);
        try {
            EventBroadcaster broadcaster = CDI.current().select(EventBroadcaster.class).get();
            if (broadcaster != null) {
                broadcaster.broadcast(sse.newEventBuilder().name("deleted").data(String.class, "org:" + id).build());
            }
        } catch (Exception ignored) {}
        return Response.noContent().build();
    }

    @GET
    public List<Organization> list(@QueryParam("page") @DefaultValue("0") int page,
                                   @QueryParam("size") @DefaultValue("20") int size) {
        OrganizationService service = CDI.current().select(OrganizationService.class).get();
        return service.list(page, size);
    }

    @GET
    @Path("/countPostalLessThan")
    public Response countPostalLessThan(@QueryParam("zip") String zip) {
    OrganizationService service = CDI.current().select(OrganizationService.class).get();
    if (zip == null) zip = "";
    zip = zip.trim();
    if (zip.isEmpty()) return Response.status(Response.Status.BAD_REQUEST).entity(java.util.Map.of("error","zip must not be empty")).build();
    int c = service.countPostalZipLessThan(zip);
        return Response.ok(c).build();
    }

    @GET
    @Path("/findFullNameContains")
    public List<Organization> findFullNameContains(@QueryParam("q") String q) {
        OrganizationService service = CDI.current().select(OrganizationService.class).get();
        return service.findByFullNameSubstring(q);
    }

    @GET
    @Path("/ratings/unique")
    public List<Double> uniqueRatings() { OrganizationService service = CDI.current().select(OrganizationService.class).get(); return service.uniqueRatings(); }

    @GET
    @Path("/avgEmployeesTop10")
    public Response avgEmployeesTop10() { OrganizationService service = CDI.current().select(OrganizationService.class).get(); return Response.ok(service.avgEmployeesTop10()).build(); }

    @POST
    @Path("/swapAddressesTop2")
    public Response swapAddressesTop2() {
    OrganizationService service = CDI.current().select(OrganizationService.class).get();
    service.swapAddressesTop2();
        return Response.noContent().build();
    }

    public static class SwapAddressesPayload {
        @Valid
        @NotNull
        public Address addr1;
        @Valid
        @NotNull
        public Address addr2;
    }

    @POST
    @Path("/swapAddressesTop2With")
    public Response swapAddressesTop2With(@Valid SwapAddressesPayload payload) {
        OrganizationService service = CDI.current().select(OrganizationService.class).get();
        List<Long> ids = service.setAddressesTop2(payload.addr1, payload.addr2);
        try {
            EventBroadcaster broadcaster = CDI.current().select(EventBroadcaster.class).get();
            if (broadcaster != null) {
                for (Long id : ids) {
                    broadcaster.broadcast(sse.newEventBuilder().name("updated").data(String.class, "org:" + id).build());
                }
            }
        } catch (Exception ignored) {}
        return Response.ok(java.util.Map.of("updatedIds", ids)).build();
    }

    @GET
    @Path("/events")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    public void register(@Context SseEventSink sink, @Context HttpHeaders headers) {
        try {

            sink.send(sse.newEventBuilder().name("init").data(String.class, "connected")
                .mediaType(MediaType.TEXT_PLAIN_TYPE)
                .build());
            EventBroadcaster broadcaster = CDI.current().select(EventBroadcaster.class).get();
            broadcaster.register(sink);
        } catch (Exception ignored) {}
    }
}
