package com.example.team_expense_manager.service;

import java.util.List;

import com.example.team_expense_manager.dto.request.EventRequestDTO;
import com.example.team_expense_manager.dto.response.EventResponseDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;

public interface EventService {

	EventResponseDTO createEvent(EventRequestDTO eventRequestDTO);

	EventResponseDTO getEventById(Long id);

	List<EventResponseDTO> getAllEvents();

	List<EventResponseDTO> searchEvents(String keyword);

	EventResponseDTO addMemberToEvent(Long eventId, Long userId);

	List<UserResponseDTO> getEventMembers(Long eventId);

	EventResponseDTO removeMemberFromEvent(Long eventId, Long userId);
}