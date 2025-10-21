//package org.example.rest;
//
//import jakarta.annotation.Priority;
//import jakarta.ws.rs.Priorities;
//import jakarta.ws.rs.container.ContainerRequestContext;
//import jakarta.ws.rs.container.ContainerRequestFilter;
//import jakarta.ws.rs.core.Response;
//import jakarta.ws.rs.ext.Provider;
//import jakarta.ws.rs.container.PreMatching;
//
//@Provider
//@PreMatching
//@Priority(Priorities.AUTHENTICATION - 1)
//public class CORSPreflightFilter implements ContainerRequestFilter {
//    @Override
//    public void filter(ContainerRequestContext requestContext) {
//        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
//            String origin = requestContext.getHeaderString("Origin");
//            if (origin == null || origin.isEmpty()) origin = "*"; // no credentials expected if *
//            Response.ResponseBuilder rb = Response.ok();
//            rb.header("Access-Control-Allow-Origin", origin)
//              .header("Vary", "Origin")
//              .header("Access-Control-Allow-Headers", requestContext.getHeaderString("Access-Control-Request-Headers") != null ? requestContext.getHeaderString("Access-Control-Request-Headers") : "origin, content-type, accept, authorization")
//              .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD")
//              .header("Access-Control-Allow-Credentials", origin.equals("*") ? "false" : "true")
//              .header("Access-Control-Max-Age", "3600");
//            requestContext.abortWith(rb.build());
//        }
//    }
//}
