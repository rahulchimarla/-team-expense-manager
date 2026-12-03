package com.example.team_expense_manager.service;

import java.util.List;

import com.example.team_expense_manager.dto.request.EventRequestDTO;
import com.example.team_expense_manager.dto.request.EventUpdateRequestDTO;
import com.example.team_expense_manager.dto.response.EventResponseDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;

public interface EventService {

	// Create event
	EventResponseDTO createEvent(EventRequestDTO eventRequestDTO);

	// Get event by ID
	EventResponseDTO getEventById(Long id);

	// Get all events
	List<EventResponseDTO> getAllEvents();

	// Search events
	List<EventResponseDTO> searchEvents(String keyword);

	// Add member to event
	EventResponseDTO addMemberToEvent(Long eventId, Long userId);

	// Get event members
	List<UserResponseDTO> getEventMembers(Long eventId);

	// Remove member from event
	EventResponseDTO removeMemberFromEvent(Long eventId, Long userId);

	// Update event
	EventResponseDTO updateEvent(Long id, EventUpdateRequestDTO eventUpdateRequestDTO);

	// Delete event
	void deleteEvent(Long id);
}