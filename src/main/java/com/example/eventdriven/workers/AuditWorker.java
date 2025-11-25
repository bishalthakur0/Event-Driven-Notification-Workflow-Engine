package com.example.eventdriven.workers;

import com.example.eventdriven.model.AuditLog;
import com.example.eventdriven.model.EventStatus;
import com.example.eventdriven.model.EventType;
import com.example.eventdriven.repository.AuditLogRepository;
import com.example.eventdriven.service.EventService;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class AuditWorker {

    private final EventService eventService;
    private final AuditLogRepository auditLogRepository;
    private final Counter processedAuditEventsCounter;

    public AuditWorker(EventService eventService, AuditLogRepository auditLogRepository, MeterRegistry meterRegistry) {
        this.eventService = eventService;
        this.auditLogRepository = auditLogRepository;
        this.processedAuditEventsCounter = meterRegistry.counter("audit.events.processed.total");
    }

    @KafkaListener(topics = "events.main", groupId = "audit-group")
    public void listen(String eventId) {
        System.out.println("Audit Worker processing event with ID: " + eventId);

        // Simulate audit logic
        AuditLog auditLog = new AuditLog();
        auditLog.setTimestamp(LocalDateTime.now());
        auditLog.setEventType(EventType.AUDIT_EVENT); // Assuming a generic audit event type
        auditLog.setEntityId(eventId);
        auditLog.setDetails("{ \"eventId\": \"" + eventId + "\", \"auditResult\": \"mock_audit\" }");
        auditLogRepository.save(auditLog);

        processedAuditEventsCounter.increment();
        eventService.updateEventStatus(Long.valueOf(eventId), EventStatus.LOGGED);
    }
}
