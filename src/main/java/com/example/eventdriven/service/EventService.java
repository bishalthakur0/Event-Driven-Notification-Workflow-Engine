package com.example.eventdriven.service;

import com.example.eventdriven.dto.EventRequest;
import com.example.eventdriven.model.Event;
import com.example.eventdriven.model.EventStatus;
import com.example.eventdriven.repository.EventRepository;
import com.example.eventdriven.kafka.KafkaProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final KafkaProducerService kafkaProducerService;
    private final Counter ingestedEventsCounter;

    public EventService(EventRepository eventRepository, KafkaProducerService kafkaProducerService,
            MeterRegistry meterRegistry) {
        this.eventRepository = eventRepository;
        this.kafkaProducerService = kafkaProducerService;
        this.ingestedEventsCounter = meterRegistry.counter("events.ingested.total");
    }

    public Event ingestEvent(EventRequest eventRequest) {
        Event event = new Event();
        event.setEventType(eventRequest.getEventType());
        event.setPayload(eventRequest.getPayload());
        event.setStatus(EventStatus.PENDING);
        event.setRetries(0);
        event.setCreatedAt(LocalDateTime.now());
        Event savedEvent = eventRepository.save(event);
        kafkaProducerService.sendMessage("events.main", savedEvent.getId().toString());
        ingestedEventsCounter.increment();
        return savedEvent;
    }

    public void updateEventStatus(Long eventId, EventStatus newStatus) {
        Optional<Event> eventOptional = eventRepository.findById(eventId);
        eventOptional.ifPresent(event -> {
            event.setStatus(newStatus);
            eventRepository.save(event);
        });
    }
}
