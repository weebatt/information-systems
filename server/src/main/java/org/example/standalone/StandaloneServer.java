package org.example.standalone;

import io.undertow.Undertow;
import org.example.config.ApplicationConfig;
import org.jboss.resteasy.plugins.server.undertow.UndertowJaxrsServer;
import io.undertow.servlet.api.DeploymentInfo;
import jakarta.servlet.MultipartConfigElement;
import org.jboss.resteasy.spi.ResteasyDeployment;
import org.jboss.resteasy.core.ResteasyDeploymentImpl;
import org.jboss.weld.environment.servlet.EnhancedListener;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataReader;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataWriter;

import java.util.ArrayList;

public class StandaloneServer {
    public static void main(String[] args) {
        // Ensure JAXB implementation is discoverable for Ehcache XML parsing on Java 11+
        // Glassfish JAXB provides com.sun.xml.bind.v2.ContextFactory
        System.setProperty("javax.xml.bind.context.factory", "com.sun.xml.bind.v2.ContextFactory");
        int port = Integer.parseInt(System.getProperty("PORT", "8080"));
        System.setProperty("STANDALONE", "true");
        UndertowJaxrsServer server = new UndertowJaxrsServer();

        ResteasyDeployment deployment = new ResteasyDeploymentImpl();
        deployment.setApplication(new ApplicationConfig());
        // Enable CDI integration
        deployment.setInjectorFactoryClass("org.jboss.resteasy.cdi.CdiInjectorFactory");
        // Multipart providers removed as multipart endpoint is not used

        DeploymentInfo di = server.undertowDeployment(deployment, "/");
        di.setContextPath("/");
        di.setDeploymentName("is-standalone");
        di.setClassLoader(StandaloneServer.class.getClassLoader());
        // Enable Servlet 3.0 multipart parsing (fallback to HttpServletRequest.getParts())
        di.setDefaultMultipartConfig(new MultipartConfigElement(System.getProperty("java.io.tmpdir")));
        // Bootstrap Weld CDI before RESTEasy servlet init
        di.addListener(new io.undertow.servlet.api.ListenerInfo(org.jboss.weld.environment.servlet.Listener.class));
        di.addListener(new io.undertow.servlet.api.ListenerInfo(EnhancedListener.class));
        // Also propagate injector factory via init param as fallback
        di.addInitParameter("resteasy.injector.factory", "org.jboss.resteasy.cdi.CdiInjectorFactory");

        server.start(Undertow.builder().addHttpListener(port, "0.0.0.0"));
        server.deploy(di);

        System.out.println("Standalone server started on http://0.0.0.0:" + port);
    }
}
