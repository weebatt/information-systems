package org.example;

import org.example.controller.DocsResource;
import org.example.exception.ConstraintViolationExceptionMapper;
import org.example.exception.PersistenceExceptionMapper;
import org.example.repository.DbInitializer;
import org.example.sse.EventBroadcaster;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.environment.se.WeldContainer;
import org.example.repository.JpaProducer;
import org.example.repository.OrganizationRepository;
import org.example.service.OrganizationService;
import org.example.controller.OrganizationResource;
import org.example.controller.OpenApiResource;
import org.example.security.BasicAuthFilter;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.media.sse.SseFeature;
import org.glassfish.jersey.jackson.JacksonFeature;

import java.net.URI;

public class App {
    public static final String BASE_URI = "http://localhost:8080/";

    public static void main(String[] args) {
    Weld weld = new Weld();
    weld.addBeanClass(JpaProducer.class);
    weld.addBeanClass(OrganizationRepository.class);
    weld.addBeanClass(OrganizationService.class);
    weld.addBeanClass(OrganizationResource.class);
    weld.addBeanClass(DbInitializer.class);
    weld.addBeanClass(EventBroadcaster.class);
    weld.addBeanClass(ConstraintViolationExceptionMapper.class);
    weld.addBeanClass(PersistenceExceptionMapper.class);
    // Import and auth components
    weld.addBeanClass(org.example.repository.ImportRepository.class);
    weld.addBeanClass(org.example.service.ImportService.class);
    weld.addBeanClass(org.example.security.BasicAuthFilter.class);
    weld.addBeanClass(org.example.validation.ValidationProducer.class);

        try (WeldContainer container = weld.initialize()) {
            try {
                org.example.repository.DbInitializer init = container.select(org.example.repository.DbInitializer.class).get();
                init.initIfNeeded();
            } catch (Exception ignored) {}
        final ResourceConfig rc = new ResourceConfig();

            // Register CDI-managed resource instances where needed
            rc.register(container.select(OrganizationResource.class).get());
            rc.register(container.select(EventBroadcaster.class).get());
            rc.register(OpenApiResource.class);
            rc.register(DocsResource.class);
            rc.register(BasicAuthFilter.class);

            rc.register(org.example.exception.ConstraintViolationExceptionMapper.class);
            rc.register(org.example.exception.PersistenceExceptionMapper.class);
            rc.register(SseFeature.class);
            rc.register(JacksonFeature.class);

            final HttpServer server = GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
            System.out.println("Server started at " + BASE_URI);
            Thread.currentThread().join();
            server.shutdownNow();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
