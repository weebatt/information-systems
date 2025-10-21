package org.example.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class DbInitializer {

    void onStartup(@Observes @Initialized(ApplicationScoped.class) Object init) {
        try { initIfNeeded(); } catch (Exception ignored) {}
    }

    public void initIfNeeded() {
        String url = System.getenv("DB_JDBC_URL");
        String user = System.getenv("DB_USER");
        String pass = System.getenv("DB_PASS");

        if (url == null || url.isEmpty() || user == null || pass == null) {
            Map<String, String> props = readPersistenceProps();
            if (url == null || url.isEmpty()) url = props.get("url");
            if (user == null || user.isEmpty()) user = props.get("user");
            if (pass == null || pass.isEmpty()) pass = props.get("password");
        }

        if (url == null || user == null || pass == null) {
            String host = System.getenv().getOrDefault("DB_HOST", "localhost");
            String port = System.getenv().getOrDefault("DB_PORT", "5432");
            String db = System.getenv().getOrDefault("DB_NAME", "studs");
            url = String.format("jdbc:postgresql://%s:%s/%s", host, port, db);
            user = user != null ? user : System.getenv().getOrDefault("DB_USER", "studs");
            pass = pass != null ? pass : System.getenv().getOrDefault("DB_PASS", "studs");
        }

        Connection conn = null;
        int attempts = 0;
        while (attempts < 10 && conn == null) {
            try {
                conn = DriverManager.getConnection(url, user, pass);
            } catch (Exception ex) {
                attempts++;
                try { Thread.sleep(500L); } catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
            }
        }
        if (conn == null) { System.err.println("DB init failed: could not connect to " + url + " after retries"); return; }
        try (Connection c = conn) {
            InputStream is = getClass().getResourceAsStream("/db/init.sql");
            if (is == null) is = getClass().getResourceAsStream("/init.sql");
            if (is == null) { System.err.println("DB init: init.sql not found on classpath (tried /db/init.sql and /init.sql)"); return; }
            try (BufferedReader r = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder stmt = new StringBuilder();
                String line;
                boolean inFunction = false;
                while ((line = r.readLine()) != null) {
                    String l = line + "\n";
                    String trimmed = line.trim();
                    if (!inFunction && (trimmed.toUpperCase().startsWith("CREATE OR REPLACE FUNCTION")
                            || trimmed.toUpperCase().startsWith("CREATE FUNCTION"))) {
                        inFunction = true;
                    }
                    stmt.append(l);
                    if (inFunction) {
                        if (line.toUpperCase().matches(".*LANGUAGE\\s+PLPGSQL\\s*;\\s*$")) {
                            try (Statement st = c.createStatement()) { st.execute(stmt.toString()); }
                            stmt.setLength(0);
                            inFunction = false;
                        }
                    } else {
                        if (trimmed.endsWith(";")) {
                            try (Statement st = c.createStatement()) { st.execute(stmt.toString()); }
                            stmt.setLength(0);
                        }
                    }
                }
                if (stmt.length() > 0) {
                    try (Statement st = c.createStatement()) { st.execute(stmt.toString()); }
                }
                System.out.println("DB init: executed init.sql");
            }
        } catch (Exception ex) {
            System.err.println("DB init failed: " + ex.getMessage());
        }
    }

    private Map<String, String> readPersistenceProps() {
        Map<String, String> props = new HashMap<>();
        try (InputStream in = getClass().getResourceAsStream("/META-INF/persistence.xml")) {
            if (in == null) return props;
            String xml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            props.put("url", extract(xml, "jakarta.persistence.jdbc.url"));
            props.put("user", extract(xml, "jakarta.persistence.jdbc.user"));
            props.put("password", extract(xml, "jakarta.persistence.jdbc.password"));
        } catch (IOException ignored) {}
        return props;
    }

    private String extract(String xml, String name) {
        Pattern p = Pattern.compile("name=\"" + Pattern.quote(name) + "\"\\s+value=\"([^\"]*)\"");
        Matcher m = p.matcher(xml);
        return m.find() ? m.group(1) : null;
    }
}
