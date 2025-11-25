package com.example.eventdriven.model;

public enum EventStatus {
    PENDING,
    PROCESSING,
    SUCCESS,
    FAILED,
    RETRYING,
    DLQ,
    NOTIFIED,
    ANALYZED,
    LOGGED
}

