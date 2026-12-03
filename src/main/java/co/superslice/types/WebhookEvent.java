package co.superslice.types;

import com.fasterxml.jackson.databind.JsonNode;

/** Response object. Unknown fields from the API are ignored. */
public class WebhookEvent {
    private String event;
    private String eventId;
    private String createdAt;
    private JsonNode data;

    public String getEvent() { return event; }
    public String getEventId() { return eventId; }
    public String getCreatedAt() { return createdAt; }
    public JsonNode getData() { return data; }

    /** The slice carried by a slice.completed or slice.failed event. */
    public Slice slice() { return co.superslice.Json.MAPPER.convertValue(data, Slice.class); }
}
