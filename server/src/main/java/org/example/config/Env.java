package org.example.config;

import io.github.cdimascio.dotenv.Dotenv;

public final class Env {
    private Env() {}

    private static class Holder {
        static final Dotenv DOTENV = Dotenv.configure()
                .ignoreIfMissing()
                .ignoreIfMalformed()
                .load();
    }

    public static String get(String key) {
        String v = System.getenv(key);
        if (v == null || v.isBlank()) v = System.getProperty(key);
        if (v == null || v.isBlank()) v = Holder.DOTENV.get(key);
        return (v != null && !v.isBlank()) ? v : null;
    }

    public static String getOrDefault(String key, String def) {
        String v = get(key);
        return v != null ? v : def;
    }
}

