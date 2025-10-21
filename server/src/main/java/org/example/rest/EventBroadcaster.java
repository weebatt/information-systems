package org.example.rest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.sse.SseEventSink;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@ApplicationScoped
public class EventBroadcaster {
    private final Set<SseEventSink> sinks = new CopyOnWriteArraySet<>();

    public void register(SseEventSink sink) { sinks.add(sink); }
    public void unregister(SseEventSink sink) { sinks.remove(sink); }

    public void broadcast(jakarta.ws.rs.sse.OutboundSseEvent event) {
        sinks.forEach(s -> {
            if (!s.isClosed()) s.send(event);
        });
    }
}
