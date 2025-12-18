package org.example.security;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.ext.Provider;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import org.example.config.Env;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class BasicAuthFilter implements ContainerRequestFilter {
    static class UserPrincipal implements Principal {
        private final String name;
        private final String role;
        UserPrincipal(String name, String role) { this.name = name; this.role = role; }
        @Override public String getName() { return name; }
        public String getRole() { return role; }
    }

    static class BasicSecurityContext implements SecurityContext {
        private final UserPrincipal principal;
        private final boolean secure;
        BasicSecurityContext(UserPrincipal principal, boolean secure) {
            this.principal = principal; this.secure = secure;
        }
        @Override public Principal getUserPrincipal() { return principal; }
        @Override public boolean isUserInRole(String role) { return principal != null && role != null && role.equals(principal.getRole()); }
        @Override public boolean isSecure() { return secure; }
        @Override public String getAuthenticationScheme() { return principal == null ? null : SecurityContext.BASIC_AUTH; }
    }

    private Map<String, String[]> loadUsers() {
        // USERS format: "user:pass:ROLE,user2:pass2:ROLE". Also accepts "user:pass" (defaults to USER role).
        String users = Env.getOrDefault("USERS", "admin:admin:ADMIN,user:user:USER");
        Map<String, String[]> map = new HashMap<>();
        for (String p : users.split(",")) {
            String[] parts = p.trim().split(":");
            if (parts.length >= 3) map.put(parts[0], new String[]{ parts[1], parts[2] });
            else if (parts.length >= 2) map.put(parts[0], new String[]{ parts[1], "USER" });
        }
        return map;
    }

    @Override
    public void filter(ContainerRequestContext ctx) {
        String auth = ctx.getHeaderString("Authorization");
        Map<String, String[]> users = loadUsers();
        if (auth != null && auth.startsWith("Basic ")) {
            try {
                String b64 = auth.substring("Basic ".length());
                String decoded = new String(Base64.getDecoder().decode(b64), StandardCharsets.UTF_8);
                int idx = decoded.indexOf(":");
                String user = idx >= 0 ? decoded.substring(0, idx) : decoded;
                String pass = idx >= 0 ? decoded.substring(idx + 1) : "";
                String[] rec = users.get(user);
                if (rec != null && rec[0].equals(pass)) {
                    ctx.setSecurityContext(new BasicSecurityContext(new UserPrincipal(user, rec[1]), ctx.getSecurityContext() != null && ctx.getSecurityContext().isSecure()));
                    return;
                } else {
                    ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED).header("WWW-Authenticate", "Basic realm=\"IS\"").build());
                    return;
                }
            } catch (IllegalArgumentException e) {
                ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED).header("WWW-Authenticate", "Basic realm=\"IS\"").build());
                return;
            }
        }
        // allow anonymous for public endpoints, but Import endpoints will enforce
        ctx.setSecurityContext(new BasicSecurityContext(null, ctx.getSecurityContext() != null && ctx.getSecurityContext().isSecure()));
    }
}
