package org.example.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.example.controller.DocsResource;
import org.example.controller.OpenApiResource;
import org.example.controller.OrganizationResource;
import org.example.exception.ConstraintViolationExceptionMapper;
import org.example.exception.PersistenceExceptionMapper;
import org.example.exception.WebApplicationExceptionMapper;
import org.example.controller.AuthResource;
import org.example.security.BasicAuthFilter;

import java.util.Set;

@ApplicationPath("/")
public class ApplicationConfig extends Application {
    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                OrganizationResource.class,
                AuthResource.class,
                OpenApiResource.class,
                DocsResource.class,
                ConstraintViolationExceptionMapper.class,
                PersistenceExceptionMapper.class,
                WebApplicationExceptionMapper.class,
                BasicAuthFilter.class
        );
    }
}
