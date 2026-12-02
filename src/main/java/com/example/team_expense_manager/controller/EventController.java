package com.example.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.team_expense_manager.dto.request.EventRequestDTO;
import com.example.team_expense_manager.dto.response.EventResponseDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;
import com.example.team_expense_manager.service.EventService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/events")
public class EventController {

	private final EventService eventService;

	public EventController(EventService eventService) {
		this.eventService = eventService;
	}

	// Create a new event
	@PostMapping
	public ResponseEntity<EventResponseDTO> createEvent(@Valid @RequestBody EventRequestDTO eventRequestDTO) {

		EventResponseDTO response = eventService.createEvent(eventRequestDTO);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// Get event by ID
	@GetMapping("/{id}")
	public ResponseEntity<EventResponseDTO> getEventById(@PathVariable Long id) {

		EventResponseDTO response = eventService.getEventById(id);

		return ResponseEntity.ok(response);
	}

	// Get all events
	@GetMapping
	public ResponseEntity<List<EventResponseDTO>> getAllEvents() {

		List<EventResponseDTO> events = eventService.getAllEvents();

		return ResponseEntity.ok(events);
	}

	// Search events by name
	@GetMapping("/search")
	public ResponseEntity<List<EventResponseDTO>> searchEvents(@RequestParam String keyword) {

		List<EventResponseDTO> events = eventService.searchEvents(keyword);

		return ResponseEntity.ok(events);
	}

	// Add member to event
	@PostMapping("/{eventId}/members/{userId}")
	public ResponseEntity<EventResponseDTO> addMemberToEvent(@PathVariable Long eventId, @PathVariable Long userId) {

		EventResponseDTO response = eventService.addMemberToEvent(eventId, userId);

		return ResponseEntity.ok(response);
	}

	// Get event members
	@GetMapping("/{eventId}/members")
	public ResponseEntity<List<UserResponseDTO>> getEventMembers(@PathVariable Long eventId) {

		List<UserResponseDTO> members = eventService.getEventMembers(eventId);

		return ResponseEntity.ok(members);
	}

	// Remove member from event
	@DeleteMapping("/{eventId}/members/{userId}")
	public ResponseEntity<EventResponseDTO> removeMemberFromEvent(@PathVariable Long eventId,
			@PathVariable Long userId) {

		EventResponseDTO response = eventService.removeMemberFromEvent(eventId, userId);

		return ResponseEntity.ok(response);
	}
}