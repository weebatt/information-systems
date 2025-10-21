package org.example;

import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;
import org.example.persistence.JpaProducer;
import org.example.persistence.OrganizationRepository;
import org.example.service.OrganizationService;
import org.example.rest.OrganizationResource;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.media.sse.SseFeature;
import org.glassfish.jersey.jackson.JacksonFeature;

import java.net.URI;

public class App {
//    public static final String BASE_URI = "http://localhost:8080/";

    public static void main(String[] args) {
    Weld weld = new Weld();
    weld.addBeanClass(JpaProducer.class);
    weld.addBeanClass(OrganizationRepository.class);
    weld.addBeanClass(OrganizationService.class);
    weld.addBeanClass(OrganizationResource.class);
    weld.addBeanClass(org.example.persistence.DbInitializer.class);
    weld.addBeanClass(org.example.rest.EventBroadcaster.class);
    weld.addBeanClass(org.example.rest.ConstraintViolationExceptionMapper.class);
    weld.addBeanClass(org.example.rest.PersistenceExceptionMapper.class);

        try (WeldContainer container = weld.initialize()) {
            try {
                org.example.persistence.DbInitializer init = container.select(org.example.persistence.DbInitializer.class).get();
                init.initIfNeeded();
            } catch (Exception ignored) {}
        final ResourceConfig rc = new ResourceConfig();

            // Register CDI-managed resource instances where needed
            rc.register(container.select(org.example.rest.OrganizationResource.class).get());
            rc.register(container.select(org.example.rest.EventBroadcaster.class).get());

            rc.register(org.example.rest.ConstraintViolationExceptionMapper.class);
            rc.register(org.example.rest.PersistenceExceptionMapper.class);
            rc.register(org.example.rest.CORSFilter.class);
            rc.register(org.example.rest.CORSPreflightFilter.class);
            rc.register(SseFeature.class);
            rc.register(JacksonFeature.class);

//            final HttpServer server = GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
//            System.out.println("Server started at " + BASE_URI);
            Thread.currentThread().join();
//            server.shutdownNow();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
