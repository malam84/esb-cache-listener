package com.example.listener;

import org.infinispan.notifications.Listener;
import org.infinispan.notifications.cachelistener.annotation.*;
import org.infinispan.notifications.cachelistener.event.*;
import javax.ws.rs.client.*;
import javax.ws.rs.core.MediaType;

@Listener(clustered = true, observation = Listener.Observation.POST)
public class ESBNotificationListener {

    private static final String ESB_ENDPOINT = "http://esb-service.myproject.svc.cluster.local:8080/esb/api/event";

    private final Client client = ClientBuilder.newClient();

    @CacheEntryCreated
    public void entryCreated(CacheEntryCreatedEvent<String, String> event) {
        if (!event.isPre()) {
            sendToESB("CREATED", event.getKey(), event.getValue());
        }
    }

    @CacheEntryModified
    public void entryModified(CacheEntryModifiedEvent<String, String> event) {
        if (!event.isPre()) {
            sendToESB("UPDATED", event.getKey(), event.getValue());
        }
    }

    @CacheEntryRemoved
    public void entryRemoved(CacheEntryRemovedEvent<String, String> event) {
        if (!event.isPre()) {
            sendToESB("REMOVED", event.getKey(), null);
        }
    }

    private void sendToESB(String type, String key, Object value) {
        try {
            client.target(ESB_ENDPOINT)
                  .request(MediaType.APPLICATION_JSON)
                  .post(Entity.json(
                      String.format("{\"eventType\":\"%s\",\"key\":\"%s\",\"value\":\"%s\"}", type, key, value)
                  ));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}