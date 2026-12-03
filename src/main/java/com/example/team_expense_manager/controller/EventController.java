package com.example.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.team_expense_manager.dto.request.EventRequestDTO;
import com.example.team_expense_manager.dto.request.EventUpdateRequestDTO;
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

	// CREATE EVENT
	@PostMapping
	public ResponseEntity<EventResponseDTO> createEvent(@Valid @RequestBody EventRequestDTO eventRequestDTO) {

		EventResponseDTO response = eventService.createEvent(eventRequestDTO);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// GET EVENT BY ID
	@GetMapping("/{id}")
	public ResponseEntity<EventResponseDTO> getEventById(@PathVariable Long id) {

		return ResponseEntity.ok(eventService.getEventById(id));
	}

	// GET ALL EVENTS
	@GetMapping
	public ResponseEntity<List<EventResponseDTO>> getAllEvents() {

		return ResponseEntity.ok(eventService.getAllEvents());
	}

	// SEARCH EVENTS
	@GetMapping("/search")
	public ResponseEntity<List<EventResponseDTO>> searchEvents(@RequestParam String keyword) {

		return ResponseEntity.ok(eventService.searchEvents(keyword));
	}

	// ADD MEMBER TO EVENT
	@PostMapping("/{eventId}/members/{userId}")
	public ResponseEntity<EventResponseDTO> addMemberToEvent(@PathVariable Long eventId, @PathVariable Long userId) {

		return ResponseEntity.ok(eventService.addMemberToEvent(eventId, userId));
	}

	// GET EVENT MEMBERS
	@GetMapping("/{eventId}/members")
	public ResponseEntity<List<UserResponseDTO>> getEventMembers(@PathVariable Long eventId) {

		return ResponseEntity.ok(eventService.getEventMembers(eventId));
	}

	// REMOVE MEMBER FROM EVENT
	@DeleteMapping("/{eventId}/members/{userId}")
	public ResponseEntity<EventResponseDTO> removeMemberFromEvent(@PathVariable Long eventId,
			@PathVariable Long userId) {

		return ResponseEntity.ok(eventService.removeMemberFromEvent(eventId, userId));
	}

	// UPDATE EVENT
	@PutMapping("/{id}")
	public ResponseEntity<EventResponseDTO> updateEvent(@PathVariable Long id,
			@Valid @RequestBody EventUpdateRequestDTO eventUpdateRequestDTO) {

		EventResponseDTO response = eventService.updateEvent(id, eventUpdateRequestDTO);

		return ResponseEntity.ok(response);
	}

	// DELETE EVENT
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {

		eventService.deleteEvent(id);

		return ResponseEntity.noContent().build();
	}
}