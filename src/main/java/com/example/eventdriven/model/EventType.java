package com.example.eventdriven.model;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum EventType {
    USER_SIGNUP,
    PRODUCT_VIEW,
    ORDER_PLACED,
    PAYMENT_FAILED,
    CUSTOM_EVENT,
    ANALYTICS_EVENT,
    AUDIT_EVENT;

    @JsonCreator
    public static EventType fromString(String value) {
        for (EventType type : EventType.values()) {
            if (type.name().equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown EventType: " + value);
    }
}
