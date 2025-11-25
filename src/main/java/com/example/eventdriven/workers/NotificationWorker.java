package com.example.eventdriven.workers;

import org.springframework.kafka.annotation.KafkaListener;
import com.example.eventdriven.model.EventStatus;
import com.example.eventdriven.service.EventService;
import org.springframework.stereotype.Component;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class NotificationWorker {

    private final EventService eventService;
    private final Counter processedEventsCounter;

    public NotificationWorker(EventService eventService, MeterRegistry meterRegistry) {
        this.eventService = eventService;
        this.processedEventsCounter = meterRegistry.counter("notification.events.processed.total");
    }

    @KafkaListener(topics = "events.main", groupId = "notification-group")
    public void listen(String eventId) {
        System.out.println("Notification Worker processing event with ID: " + eventId);
        // Simulate notification logic
        eventService.updateEventStatus(Long.valueOf(eventId), EventStatus.NOTIFIED);
        processedEventsCounter.increment();
    }
}
