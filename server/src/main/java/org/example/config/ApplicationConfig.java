package org.example.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.example.controller.DocsResource;
import org.example.controller.OpenApiResource;
import org.example.controller.OrganizationResource;
import org.example.controller.ImportResource;
import org.example.controller.AdminResource;
import org.example.standalone.RequestTxFilter;
import org.example.exception.ConstraintViolationExceptionMapper;
import org.example.exception.PersistenceExceptionMapper;
import org.example.exception.WebApplicationExceptionMapper;
import org.example.exception.StorageExceptionMapper;
import org.example.controller.AuthResource;
import org.example.security.BasicAuthFilter;
import org.jboss.resteasy.plugins.providers.jackson.ResteasyJackson2Provider;
import org.example.exception.GenericExceptionMapper;

import java.util.Set;

@ApplicationPath("/")
public class ApplicationConfig extends Application {
    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                OrganizationResource.class,
                ImportResource.class,
                AuthResource.class,
                AdminResource.class,
                ResteasyJackson2Provider.class,
                OpenApiResource.class,
                DocsResource.class,
                ConstraintViolationExceptionMapper.class,
                PersistenceExceptionMapper.class,
                StorageExceptionMapper.class,
                WebApplicationExceptionMapper.class,
                GenericExceptionMapper.class,
                BasicAuthFilter.class,
                RequestTxFilter.class
        );
    }
}
