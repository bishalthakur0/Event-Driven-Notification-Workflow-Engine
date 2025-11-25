package com.example.eventdriven.workers;

import com.example.eventdriven.model.AnalyticsEvent;
import com.example.eventdriven.model.EventStatus;
import com.example.eventdriven.model.EventType;
import com.example.eventdriven.repository.AnalyticsEventRepository;
import com.example.eventdriven.service.EventService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AnalyticsWorker {

    private final EventService eventService;
    private final AnalyticsEventRepository analyticsEventRepository;
    private final Counter processedAnalyticsEventsCounter;

    public AnalyticsWorker(EventService eventService, AnalyticsEventRepository analyticsEventRepository,
            MeterRegistry meterRegistry) {
        this.eventService = eventService;
        this.analyticsEventRepository = analyticsEventRepository;
        this.processedAnalyticsEventsCounter = meterRegistry.counter("analytics.events.processed.total");
    }

    @KafkaListener(topics = "events.main", groupId = "analytics-group")
    public void listen(String eventId) {
        System.out.println("Analytics Worker processing event with ID: " + eventId);

        // Simulate analytics logic
        AnalyticsEvent analyticsEvent = new AnalyticsEvent();
        analyticsEvent.setTimestamp(LocalDateTime.now());
        analyticsEvent.setEventType(EventType.ANALYTICS_EVENT); // Assuming a generic analytics event type
        analyticsEvent.setEventName("EventProcessed");
        analyticsEvent.setPayload("{ \"eventId\": \"" + eventId + "\", \"analysisResult\": \"mock_analysis\" }");
        analyticsEventRepository.save(analyticsEvent);

        processedAnalyticsEventsCounter.increment();
        eventService.updateEventStatus(Long.valueOf(eventId), EventStatus.ANALYZED);
    }
}
