package org.example.cache;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CacheStatsToggle {
    private volatile boolean enabled = false;
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
}

