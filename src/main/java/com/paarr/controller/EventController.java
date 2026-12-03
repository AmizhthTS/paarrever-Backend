
package com.paarr.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.paarr.dto.ApiResponse;
import com.paarr.dto.EventDTO;
import com.paarr.dto.EventResponseDTO;
import com.paarr.service.EventService;

@RestController
@RequestMapping("/api/v1/cms/events")
@CrossOrigin(origins = "*")
public class EventController {

    @Autowired
    private EventService eventService;

    // Public API - Get events
    @GetMapping
    public ResponseEntity<ApiResponse<List<EventResponseDTO>>> list(
            @RequestParam(defaultValue = "All") String category,
            @RequestParam(defaultValue = "true") boolean activeOnly) {

        List<EventResponseDTO> events = eventService.list(category, activeOnly);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200, "Events fetched successfully", events));
    }

    // Admin / Manager - Create event
    @PostMapping
    public ResponseEntity<ApiResponse<EventResponseDTO>> save(
            @RequestBody EventDTO dto) {

        dto.setId(null);

        EventResponseDTO savedEvent = eventService.save(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new ApiResponse<>(
                        true, 201, "Event created successfully", savedEvent));
    }

    // Admin / Manager - Update event
    // Additional endpoint following your CRUD requirement
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponseDTO>> update(
            @PathVariable String id,
            @RequestBody EventDTO dto) {

        dto.setId(id);

        EventResponseDTO updatedEvent = eventService.save(dto);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200, "Event updated successfully", updatedEvent));
    }

    // Admin / Manager - Delete event
    // Soft delete
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable String id) {

        eventService.delete(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200, "Event deleted successfully", null));
    }

    // Admin / Manager - Get individual event
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponseDTO>> get(
            @PathVariable String id) {

        EventResponseDTO event = eventService.get(id);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true, 200, "Event fetched successfully", event));
    }
}
