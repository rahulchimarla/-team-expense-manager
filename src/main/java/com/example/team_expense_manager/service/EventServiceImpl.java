package com.example.team_expense_manager.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.request.EventRequestDTO;
import com.example.team_expense_manager.dto.request.EventUpdateRequestDTO;
import com.example.team_expense_manager.dto.response.EventResponseDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;
import com.example.team_expense_manager.entity.Event;
import com.example.team_expense_manager.entity.EventMemberRole;
import com.example.team_expense_manager.entity.RoleEntity;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.enums.Role;
import com.example.team_expense_manager.exception.DuplicateResourceException;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.EventMemberRoleRepository;
import com.example.team_expense_manager.repository.EventRepository;
import com.example.team_expense_manager.repository.ExpenseRepository;
import com.example.team_expense_manager.repository.RoleRepository;
import com.example.team_expense_manager.repository.UserRepository;

@Service
@Transactional
public class EventServiceImpl implements EventService {

	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	private final ExpenseRepository expenseRepository;
	private final EventAuthorizationService eventAuthorizationService;
	private final RoleRepository roleRepository;
	private final EventMemberRoleRepository eventMemberRoleRepository;

	public EventServiceImpl(EventRepository eventRepository, UserRepository userRepository,
			ExpenseRepository expenseRepository, EventAuthorizationService eventAuthorizationService,
			RoleRepository roleRepository, EventMemberRoleRepository eventMemberRoleRepository) {

		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
		this.expenseRepository = expenseRepository;
		this.eventAuthorizationService = eventAuthorizationService;
		this.roleRepository = roleRepository;
		this.eventMemberRoleRepository = eventMemberRoleRepository;
	}

	// CREATE EVENT
	@Override
	public EventResponseDTO createEvent(EventRequestDTO eventRequestDTO) {

		if (eventRequestDTO.getEndDate().isBefore(eventRequestDTO.getStartDate())) {
			throw new IllegalArgumentException("End date cannot be earlier than start date");
		}

		Long currentUserId = eventAuthorizationService.getCurrentUserId();

		User currentUser = userRepository.findById(currentUserId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + currentUserId));

		Event event = new Event();

		event.setEventName(eventRequestDTO.getEventName());
		event.setDescription(eventRequestDTO.getDescription());
		event.setStartDate(eventRequestDTO.getStartDate());
		event.setEndDate(eventRequestDTO.getEndDate());

		Event savedEvent = eventRepository.save(event);

		currentUser.getEvents().add(savedEvent);
		savedEvent.getMembers().add(currentUser);

		userRepository.save(currentUser);

		// Assign EVENT_ADMIN role to event creator
		RoleEntity eventAdminRole = roleRepository.findByName(Role.EVENT_ADMIN)
				.orElseThrow(() -> new IllegalStateException("EVENT_ADMIN role not found in database"));

		EventMemberRole eventMemberRole = new EventMemberRole();

		eventMemberRole.setEvent(savedEvent);
		eventMemberRole.setUser(currentUser);
		eventMemberRole.setRole(eventAdminRole);

		eventMemberRoleRepository.save(eventMemberRole);

		return convertToResponseDTO(savedEvent);
	}

	// GET EVENT BY ID
	@Override
	@Transactional(readOnly = true)
	public EventResponseDTO getEventById(Long id) {

		eventAuthorizationService.checkEventMembership(id);

		Event event = eventRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + id));

		return convertToResponseDTO(event);
	}

	// GET ALL EVENTS
	@Override
	@Transactional(readOnly = true)
	public List<EventResponseDTO> getAllEvents() {

		Long currentUserId = eventAuthorizationService.getCurrentUserId();

		User currentUser = userRepository.findById(currentUserId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + currentUserId));

		List<EventResponseDTO> responseList = new ArrayList<>();

		for (Event event : currentUser.getEvents()) {
			responseList.add(convertToResponseDTO(event));
		}

		return responseList;
	}

	// SEARCH EVENTS
	@Override
	@Transactional(readOnly = true)
	public List<EventResponseDTO> searchEvents(String keyword) {

		Long currentUserId = eventAuthorizationService.getCurrentUserId();

		User currentUser = userRepository.findById(currentUserId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + currentUserId));

		List<EventResponseDTO> responseList = new ArrayList<>();

		String searchKeyword = keyword.toLowerCase();

		for (Event event : currentUser.getEvents()) {

			if (event.getEventName().toLowerCase().contains(searchKeyword)) {
				responseList.add(convertToResponseDTO(event));
			}
		}

		return responseList;
	}

	// ADD MEMBER TO EVENT
	@Override
	public EventResponseDTO addMemberToEvent(Long eventId, Long userId) {

		// Only EVENT_ADMIN or SUPER_ADMIN can add members
		eventAuthorizationService.checkEventAdmin(eventId);

		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

		if (user.getEvents().contains(event)) {
			throw new DuplicateResourceException("User is already a member of this event");
		}

		// Add user to event membership
		user.getEvents().add(event);
		event.getMembers().add(user);

		userRepository.save(user);

		// Retrieve default USER role
		RoleEntity userRole = roleRepository.findByName(Role.USER)
				.orElseThrow(() -> new IllegalStateException("USER role not found in database"));

		// Create event-specific role assignment
		EventMemberRole eventMemberRole = new EventMemberRole();

		eventMemberRole.setEvent(event);
		eventMemberRole.setUser(user);
		eventMemberRole.setRole(userRole);

		// Save event-specific role assignment
		eventMemberRoleRepository.save(eventMemberRole);

		return convertToResponseDTO(event);
	}

	// GET EVENT MEMBERS
	@Override
	@Transactional(readOnly = true)
	public List<UserResponseDTO> getEventMembers(Long eventId) {

		eventAuthorizationService.checkEventMembership(eventId);

		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		List<UserResponseDTO> responseList = new ArrayList<>();

		for (User user : event.getMembers()) {
			responseList.add(convertUserToResponseDTO(user));
		}

		return responseList;
	}

	// REMOVE MEMBER FROM EVENT
	@Override
	public EventResponseDTO removeMemberFromEvent(Long eventId, Long userId) {

		// Only EVENT_ADMIN or SUPER_ADMIN can remove members
		eventAuthorizationService.checkEventAdmin(eventId);

		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

		if (!user.getEvents().contains(event)) {
			throw new ResourceNotFoundException("User is not a member of this event");
		}

		// Remove the event-specific role assignment
		EventMemberRole memberRole = eventMemberRoleRepository.findByEventIdAndUserId(eventId, userId).orElse(null);

		if (memberRole != null) {
			eventMemberRoleRepository.delete(memberRole);
		}

		// Remove user from event membership
		user.getEvents().remove(event);
		event.getMembers().remove(user);

		userRepository.save(user);

		return convertToResponseDTO(event);
	}

	// UPDATE EVENT
	@Override
	public EventResponseDTO updateEvent(Long id, EventUpdateRequestDTO eventUpdateRequestDTO) {

		// Only EVENT_ADMIN and SUPER_ADMIN can update event details
		eventAuthorizationService.checkEventAdmin(id);

		Event event = eventRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + id));

		if (eventUpdateRequestDTO.getEndDate().isBefore(eventUpdateRequestDTO.getStartDate())) {

			throw new IllegalArgumentException("End date cannot be earlier than start date");
		}

		event.setEventName(eventUpdateRequestDTO.getEventName());
		event.setDescription(eventUpdateRequestDTO.getDescription());
		event.setStartDate(eventUpdateRequestDTO.getStartDate());
		event.setEndDate(eventUpdateRequestDTO.getEndDate());

		Event updatedEvent = eventRepository.save(event);

		return convertToResponseDTO(updatedEvent);
	}

	// DELETE EVENT
	@Override
	public void deleteEvent(Long id) {

		// Only EVENT_ADMIN or SUPER_ADMIN can delete events
		eventAuthorizationService.checkEventAdmin(id);

		Event event = eventRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + id));

		// Prevent deletion if expenses exist
		if (expenseRepository.existsByEventId(id)) {
			throw new IllegalStateException(
					"Cannot delete event because it contains expenses. " + "Delete or reassign its expenses first.");
		}

		// STEP 1: Delete event-specific role mappings
		List<EventMemberRole> eventRoles = eventMemberRoleRepository.findByEventId(id);

		eventMemberRoleRepository.deleteAll(eventRoles);

		// STEP 2: Remove event membership from users
		if (event.getMembers() != null) {

			for (User member : new HashSet<>(event.getMembers())) {

				if (member.getEvents() != null) {
					member.getEvents().remove(event);
					userRepository.save(member);
				}
			}

			event.getMembers().clear();
		}

		// STEP 3: Delete the event
		eventRepository.delete(event);
	}

	// CONVERT USER ENTITY TO RESPONSE DTO
	private UserResponseDTO convertUserToResponseDTO(User user) {

		UserResponseDTO responseDTO = new UserResponseDTO();

		responseDTO.setId(user.getId());
		responseDTO.setFullName(user.getFullName());
		responseDTO.setEmail(user.getEmail());
		responseDTO.setPhoneNumber(user.getPhoneNumber());
		responseDTO.setCreatedAt(user.getCreatedAt());

		return responseDTO;
	}

	// CONVERT EVENT ENTITY TO RESPONSE DTO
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