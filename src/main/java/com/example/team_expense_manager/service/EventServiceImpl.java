package com.example.team_expense_manager.service;

import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.request.EventRequestDTO;
import com.example.team_expense_manager.dto.response.EventResponseDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;
import com.example.team_expense_manager.entity.Event;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.exception.DuplicateResourceException;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.EventRepository;
import com.example.team_expense_manager.repository.UserRepository;

@Service
public class EventServiceImpl implements EventService {

	private final EventRepository eventRepository;
	private final UserRepository userRepository;

	public EventServiceImpl(EventRepository eventRepository, UserRepository userRepository) {
		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
	}

	// Create a new event
	@Override
	@Transactional
	public EventResponseDTO createEvent(EventRequestDTO eventRequestDTO) {

		Event event = new Event();

		event.setEventName(eventRequestDTO.getEventName());
		event.setDescription(eventRequestDTO.getDescription());
		event.setStartDate(eventRequestDTO.getStartDate());
		event.setEndDate(eventRequestDTO.getEndDate());

		Event savedEvent = eventRepository.save(event);

		return convertToResponseDTO(savedEvent);
	}

	// Get event by ID
	@Override
	@Transactional(readOnly = true)
	public EventResponseDTO getEventById(Long id) {

		Event event = eventRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + id));

		return convertToResponseDTO(event);
	}

	// Get all events
	@Override
	@Transactional(readOnly = true)
	public List<EventResponseDTO> getAllEvents() {

		return eventRepository.findAll().stream().map(this::convertToResponseDTO).toList();
	}

	// Search events by name
	@Override
	@Transactional(readOnly = true)
	public List<EventResponseDTO> searchEvents(String keyword) {

		return eventRepository.findByEventNameContainingIgnoreCase(keyword).stream().map(this::convertToResponseDTO)
				.toList();
	}

	// Add member to event
	@Override
	@Transactional
	public EventResponseDTO addMemberToEvent(Long eventId, Long userId) {

		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

		if (event.getMembers() == null) {
			event.setMembers(new HashSet<>());
		}

		if (user.getEvents() == null) {
			user.setEvents(new HashSet<>());
		}

		if (event.getMembers().contains(user)) {
			throw new DuplicateResourceException("User is already a member of this event");
		}

		event.getMembers().add(user);
		user.getEvents().add(event);

		userRepository.save(user);

		return convertToResponseDTO(event);
	}

	// Get all members of an event
	@Override
	@Transactional(readOnly = true)
	public List<UserResponseDTO> getEventMembers(Long eventId) {

		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		return event.getMembers().stream().map(this::convertUserToResponseDTO).toList();
	}

	// Remove member from event
	@Override
	@Transactional
	public EventResponseDTO removeMemberFromEvent(Long eventId, Long userId) {

		// Find event
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// Find user
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

		// Check whether user belongs to event
		if (event.getMembers() == null || !event.getMembers().contains(user)) {

			throw new ResourceNotFoundException("User is not a member of this event");
		}

		// Remove relationship from both sides
		event.getMembers().remove(user);
		user.getEvents().remove(event);

		// Save owning side of Many-to-Many relationship
		userRepository.save(user);

		return convertToResponseDTO(event);
	}

	// Convert User Entity into UserResponseDTO
	private UserResponseDTO convertUserToResponseDTO(User user) {

		UserResponseDTO responseDTO = new UserResponseDTO();

		responseDTO.setId(user.getId());
		responseDTO.setFullName(user.getFullName());
		responseDTO.setEmail(user.getEmail());
		responseDTO.setPhoneNumber(user.getPhoneNumber());
		responseDTO.setCreatedAt(user.getCreatedAt());

		return responseDTO;
	}

	// Convert Event Entity into EventResponseDTO
	private EventResponseDTO convertToResponseDTO(Event event) {

		EventResponseDTO responseDTO = new EventResponseDTO();

		responseDTO.setId(event.getId());
		responseDTO.setEventName(event.getEventName());
		responseDTO.setDescription(event.getDescription());
		responseDTO.setStartDate(event.getStartDate());
		responseDTO.setEndDate(event.getEndDate());
		responseDTO.setCreatedAt(event.getCreatedAt());

		responseDTO.setTotalMembers(event.getMembers() == null ? 0 : event.getMembers().size());

		responseDTO.setTotalExpenses(event.getExpenses() == null ? 0 : event.getExpenses().size());

		return responseDTO;
	}
}