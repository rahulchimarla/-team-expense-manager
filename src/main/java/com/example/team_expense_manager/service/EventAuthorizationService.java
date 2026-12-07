package com.example.team_expense_manager.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.entity.Event;
import com.example.team_expense_manager.entity.EventMemberRole;
import com.example.team_expense_manager.entity.RoleEntity;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.enums.Role;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.EventMemberRoleRepository;
import com.example.team_expense_manager.repository.EventRepository;
import com.example.team_expense_manager.repository.UserGlobalRoleRepository;
import com.example.team_expense_manager.repository.UserRepository;

@Service
public class EventAuthorizationService {

	private final EventRepository eventRepository;
	private final UserRepository userRepository;
	private final EventMemberRoleRepository eventMemberRoleRepository;
	private final UserGlobalRoleRepository userGlobalRoleRepository;

	public EventAuthorizationService(EventRepository eventRepository, UserRepository userRepository,
			EventMemberRoleRepository eventMemberRoleRepository, UserGlobalRoleRepository userGlobalRoleRepository) {

		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
		this.eventMemberRoleRepository = eventMemberRoleRepository;
		this.userGlobalRoleRepository = userGlobalRoleRepository;
	}

	// Get currently authenticated user
	private User getAuthenticatedUser() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated()
				|| "anonymousUser".equals(authentication.getPrincipal())) {

			throw new AccessDeniedException("Authentication is required");
		}

		String email = authentication.getName();

		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
	}

	// Check whether the user is a global SUPER_ADMIN
	private boolean isSuperAdmin(Long userId) {

		return userGlobalRoleRepository.findByUserIdAndRoleName(userId, Role.SUPER_ADMIN).isPresent();
	}

	// Check whether the logged-in user belongs to an event
	// SUPER_ADMIN can access any existing event
	@Transactional(readOnly = true)
	public void checkEventMembership(Long eventId) {

		User user = getAuthenticatedUser();

		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// Allow global SUPER_ADMIN
		if (isSuperAdmin(user.getId())) {
			return;
		}

		// Check normal event membership
		boolean isMember = event.getMembers().stream().anyMatch(member -> member.getId().equals(user.getId()));

		if (!isMember) {
			throw new AccessDeniedException("You are not authorized to access this event");
		}
	}

	// Check whether the logged-in user is EVENT_ADMIN or SUPER_ADMIN
	@Transactional(readOnly = true)
	public void checkEventAdmin(Long eventId) {

		User user = getAuthenticatedUser();

		// Verify that the event exists
		eventRepository.findById(eventId)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + eventId));

		// Allow global SUPER_ADMIN
		if (isSuperAdmin(user.getId())) {
			return;
		}

		// Find event-specific role
		EventMemberRole eventMemberRole = eventMemberRoleRepository.findByEventIdAndUserId(eventId, user.getId())
				.orElseThrow(() -> new AccessDeniedException("You are not authorized to administer this event"));

		RoleEntity assignedRole = eventMemberRole.getRole();

		// Only EVENT_ADMIN can manage the event
		if (assignedRole == null || assignedRole.getName() != Role.EVENT_ADMIN) {

			throw new AccessDeniedException("Only event administrators can perform this action");
		}
	}

	// Get the currently authenticated user's ID
	@Transactional(readOnly = true)
	public Long getCurrentUserId() {

		User user = getAuthenticatedUser();

		return user.getId();
	}
}