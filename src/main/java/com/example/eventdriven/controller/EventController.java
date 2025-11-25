package com.example.eventdriven.controller;

import com.example.eventdriven.dto.EventRequest;
import com.example.eventdriven.model.Event;
import com.example.eventdriven.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    @Autowired
    private EventService eventService;

    @PostMapping
    public ResponseEntity<Event> ingestEvent(@RequestBody EventRequest eventRequest) {
        Event event = eventService.ingestEvent(eventRequest);
        return ResponseEntity.ok(event);
    }
}

