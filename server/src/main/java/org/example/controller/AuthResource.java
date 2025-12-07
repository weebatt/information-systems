package org.example.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
public class AuthResource {
    @GET
    @Path("/me")
    public Map<String, Object> me(@Context SecurityContext sc) {
        Map<String, Object> res = new HashMap<>();
        Principal p = sc != null ? sc.getUserPrincipal() : null;
        String role = null;
        if (p != null) {
            role = sc != null && sc.isUserInRole("ADMIN") ? "ADMIN" : "USER";
        }
        res.put("authenticated", p != null);
        res.put("username", p != null ? p.getName() : null);
        res.put("role", role);
        return res;
    }
}

