package com.example.eventdriven.dto;

import com.example.eventdriven.model.EventType;

public class EventRequest {
    private EventType eventType;
    private String payload;

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }
}

