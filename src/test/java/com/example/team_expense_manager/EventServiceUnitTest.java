package com.example.team_expense_manager;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import com.example.team_expense_manager.service.EventAuthorizationService;
import com.example.team_expense_manager.service.EventServiceImpl;

@ExtendWith(MockitoExtension.class)
class EventServiceUnitTest {

	@Mock
	private EventRepository eventRepository;

	@Mock
	private UserRepository userRepository;

	@Mock
	private ExpenseRepository expenseRepository;

	@Mock
	private EventAuthorizationService eventAuthorizationService;

	@Mock
	private RoleRepository roleRepository;

	@Mock
	private EventMemberRoleRepository eventMemberRoleRepository;

	@InjectMocks
	private EventServiceImpl eventService;

	// Helper methods

	private Event createEvent() {
		Event event = new Event();
		event.setId(101L);
		event.setEventName("Goa Trip");
		event.setDescription("Friends trip to Goa");
		event.setStartDate(LocalDate.now().plusDays(1));
		event.setEndDate(LocalDate.now().plusDays(5));
		return event;
	}

	private User createUser() {
		User user = new User();
		user.setId(1L);
		user.setFullName("Rahul");
		user.setEmail("rahul@example.com");
		return user;
	}

	private RoleEntity createRole(Role role) {
		RoleEntity entity = new RoleEntity();
		entity.setId(1L);
		entity.setName(role);
		return entity;
	}

	private EventRequestDTO createEventRequest() {
		EventRequestDTO request = new EventRequestDTO();
		request.setEventName("Goa Trip");
		request.setDescription("Friends trip to Goa");
		request.setStartDate(LocalDate.now().plusDays(1));
		request.setEndDate(LocalDate.now().plusDays(5));
		return request;
	}

	private EventUpdateRequestDTO createUpdateRequest() {
		EventUpdateRequestDTO request = new EventUpdateRequestDTO();
		request.setEventName("Updated Goa Trip");
		request.setDescription("Updated trip details");
		request.setStartDate(LocalDate.now().plusDays(2));
		request.setEndDate(LocalDate.now().plusDays(6));
		return request;
	}

	// 1. CREATE EVENT

	@Test
	void testCreateEventSuccessfully() {

		EventRequestDTO request = createEventRequest();
		User user = createUser();

		RoleEntity adminRole = createRole(Role.EVENT_ADMIN);

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
			Event event = invocation.getArgument(0);
			event.setId(101L);
			return event;
		});

		when(roleRepository.findByName(Role.EVENT_ADMIN)).thenReturn(Optional.of(adminRole));

		EventResponseDTO response = eventService.createEvent(request);

		assertNotNull(response);
		assertEquals(101L, response.getId());
		assertEquals("Goa Trip", response.getEventName());
		assertEquals(1, response.getTotalMembers());
		assertEquals(0, response.getTotalExpenses());

		verify(eventRepository).save(any(Event.class));
		verify(userRepository).save(user);
		verify(eventMemberRoleRepository).save(any(EventMemberRole.class));
	}

	@Test
	void testCreateEventWithInvalidDates() {

		EventRequestDTO request = createEventRequest();
		request.setStartDate(LocalDate.now().plusDays(5));
		request.setEndDate(LocalDate.now().plusDays(2));

		assertThrows(IllegalArgumentException.class, () -> eventService.createEvent(request));

		verify(eventRepository, never()).save(any(Event.class));
	}

	@Test
	void testCreateEventWhenUserNotFound() {

		EventRequestDTO request = createEventRequest();

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.createEvent(request));

		verify(eventRepository, never()).save(any(Event.class));
	}

	@Test
	void testCreateEventWhenAdminRoleNotFound() {

		EventRequestDTO request = createEventRequest();
		User user = createUser();

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> {
			Event event = invocation.getArgument(0);
			event.setId(101L);
			return event;
		});

		when(roleRepository.findByName(Role.EVENT_ADMIN)).thenReturn(Optional.empty());

		assertThrows(IllegalStateException.class, () -> eventService.createEvent(request));

		verify(eventMemberRoleRepository, never()).save(any(EventMemberRole.class));
	}

	// 2. GET EVENT BY ID

	@Test
	void testGetEventByIdSuccessfully() {

		Event event = createEvent();

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));

		EventResponseDTO response = eventService.getEventById(101L);

		assertNotNull(response);
		assertEquals(101L, response.getId());
		assertEquals("Goa Trip", response.getEventName());

		verify(eventAuthorizationService).checkEventMembership(101L);
	}

	@Test
	void testGetEventByIdNotFound() {

		when(eventRepository.findById(101L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.getEventById(101L));

		verify(eventAuthorizationService).checkEventMembership(101L);
	}

	// 3. GET ALL EVENTS

	@Test
	void testGetAllEventsSuccessfully() {

		User user = createUser();
		user.getEvents().add(createEvent());

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		List<EventResponseDTO> response = eventService.getAllEvents();

		assertEquals(1, response.size());
		assertEquals("Goa Trip", response.get(0).getEventName());
	}

	@Test
	void testGetAllEventsWhenUserNotFound() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.getAllEvents());
	}

	// 4. SEARCH EVENTS

	@Test
	void testSearchEventsSuccessfully() {

		User user = createUser();
		user.getEvents().add(createEvent());

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		List<EventResponseDTO> response = eventService.searchEvents("Goa");

		assertEquals(1, response.size());
		assertEquals("Goa Trip", response.get(0).getEventName());
	}

	@Test
	void testSearchEventsWithNoMatch() {

		User user = createUser();
		user.getEvents().add(createEvent());

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		List<EventResponseDTO> response = eventService.searchEvents("Hyderabad");

		assertTrue(response.isEmpty());
	}

	@Test
	void testSearchEventsWhenUserNotFound() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.searchEvents("Goa"));
	}

	// 5. ADD MEMBER TO EVENT

	@Test
	void testAddMemberToEventSuccessfully() {

		Event event = createEvent();
		User user = new User();
		user.setId(2L);
		user.setFullName("Test User");

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));
		when(userRepository.findById(2L)).thenReturn(Optional.of(user));
		when(roleRepository.findByName(Role.USER)).thenReturn(Optional.of(createRole(Role.USER)));

		EventResponseDTO response = eventService.addMemberToEvent(101L, 2L);

		assertNotNull(response);
		assertEquals(101L, response.getId());
		assertEquals(1, response.getTotalMembers());

		verify(eventAuthorizationService).checkEventAdmin(101L);
		verify(userRepository).save(user);
		verify(eventMemberRoleRepository).save(any(EventMemberRole.class));
	}

	@Test
	void testAddMemberWhenEventNotFound() {

		when(eventRepository.findById(101L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.addMemberToEvent(101L, 2L));

		verify(eventMemberRoleRepository, never()).save(any(EventMemberRole.class));
	}

	@Test
	void testAddMemberWhenUserNotFound() {

		when(eventRepository.findById(101L)).thenReturn(Optional.of(createEvent()));
		when(userRepository.findById(2L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.addMemberToEvent(101L, 2L));
	}

	@Test
	void testAddExistingMemberToEvent() {

		Event event = createEvent();
		User user = createUser();
		user.getEvents().add(event);

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		assertThrows(DuplicateResourceException.class, () -> eventService.addMemberToEvent(101L, 1L));

		verify(userRepository, never()).save(user);
	}

	@Test
	void testAddMemberWhenUserRoleNotFound() {

		Event event = createEvent();
		User user = createUser();

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(roleRepository.findByName(Role.USER)).thenReturn(Optional.empty());

		assertThrows(IllegalStateException.class, () -> eventService.addMemberToEvent(101L, 1L));

		verify(eventMemberRoleRepository, never()).save(any(EventMemberRole.class));
	}

	// 6. GET EVENT MEMBERS

	@Test
	void testGetEventMembersSuccessfully() {

		Event event = createEvent();
		event.getMembers().add(createUser());

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));

		List<UserResponseDTO> response = eventService.getEventMembers(101L);

		assertEquals(1, response.size());
		assertEquals("Rahul", response.get(0).getFullName());

		verify(eventAuthorizationService).checkEventMembership(101L);
	}

	@Test
	void testGetEventMembersWhenEventNotFound() {

		when(eventRepository.findById(101L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.getEventMembers(101L));
	}

	// 7. REMOVE MEMBER FROM EVENT

	@Test
	void testRemoveMemberSuccessfully() {

		Event event = createEvent();
		User user = createUser();

		user.getEvents().add(event);
		event.getMembers().add(user);

		EventMemberRole memberRole = new EventMemberRole();

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		when(eventMemberRoleRepository.findByEventIdAndUserId(101L, 1L)).thenReturn(Optional.of(memberRole));

		EventResponseDTO response = eventService.removeMemberFromEvent(101L, 1L);

		assertNotNull(response);
		assertEquals(0, response.getTotalMembers());

		verify(eventMemberRoleRepository).delete(memberRole);
		verify(userRepository).save(user);
	}

	@Test
	void testRemoveMemberWhenEventNotFound() {

		when(eventRepository.findById(101L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.removeMemberFromEvent(101L, 1L));
	}

	@Test
	void testRemoveMemberWhenUserNotFound() {

		when(eventRepository.findById(101L)).thenReturn(Optional.of(createEvent()));
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.removeMemberFromEvent(101L, 1L));
	}

	@Test
	void testRemoveUserWhoIsNotEventMember() {

		Event event = createEvent();
		User user = createUser();

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		assertThrows(ResourceNotFoundException.class, () -> eventService.removeMemberFromEvent(101L, 1L));

		verify(userRepository, never()).save(user);
	}

	// 8. UPDATE EVENT

	@Test
	void testUpdateEventSuccessfully() {

		Event event = createEvent();
		EventUpdateRequestDTO request = createUpdateRequest();

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));
		when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

		EventResponseDTO response = eventService.updateEvent(101L, request);

		assertNotNull(response);
		assertEquals("Updated Goa Trip", response.getEventName());
		assertEquals("Updated trip details", response.getDescription());

		verify(eventAuthorizationService).checkEventAdmin(101L);
		verify(eventRepository).save(event);
	}

	@Test
	void testUpdateEventWhenEventNotFound() {

		when(eventRepository.findById(101L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.updateEvent(101L, createUpdateRequest()));

		verify(eventRepository, never()).save(any(Event.class));
	}

	@Test
	void testUpdateEventWithInvalidDates() {

		Event event = createEvent();
		EventUpdateRequestDTO request = createUpdateRequest();

		request.setStartDate(LocalDate.now().plusDays(10));
		request.setEndDate(LocalDate.now().plusDays(2));

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));

		assertThrows(IllegalArgumentException.class, () -> eventService.updateEvent(101L, request));

		verify(eventRepository, never()).save(any(Event.class));
	}

	// 9. DELETE EVENT

	@Test
	void testDeleteEventSuccessfully() {

		Event event = createEvent();
		User user = createUser();

		user.getEvents().add(event);
		event.getMembers().add(user);

		List<EventMemberRole> roles = new ArrayList<>();
		roles.add(new EventMemberRole());

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));
		when(expenseRepository.existsByEventId(101L)).thenReturn(false);
		when(eventMemberRoleRepository.findByEventId(101L)).thenReturn(roles);

		assertDoesNotThrow(() -> eventService.deleteEvent(101L));

		verify(eventMemberRoleRepository).deleteAll(roles);
		verify(userRepository).save(user);
		verify(eventRepository).delete(event);

		assertTrue(event.getMembers().isEmpty());
		assertTrue(user.getEvents().isEmpty());
	}

	@Test
	void testDeleteEventWhenEventNotFound() {

		when(eventRepository.findById(101L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> eventService.deleteEvent(101L));

		verify(eventRepository, never()).delete(any(Event.class));
	}

	@Test
	void testDeleteEventContainingExpenses() {

		when(eventRepository.findById(101L)).thenReturn(Optional.of(createEvent()));
		when(expenseRepository.existsByEventId(101L)).thenReturn(true);

		assertThrows(IllegalStateException.class, () -> eventService.deleteEvent(101L));

		verify(eventRepository, never()).delete(any(Event.class));
		verify(eventMemberRoleRepository, never()).deleteAll(anyList());
	}

	@Test
	void testDeleteEventWithoutRoleMappings() {

		Event event = createEvent();

		when(eventRepository.findById(101L)).thenReturn(Optional.of(event));
		when(expenseRepository.existsByEventId(101L)).thenReturn(false);
		when(eventMemberRoleRepository.findByEventId(101L)).thenReturn(new ArrayList<>());

		assertDoesNotThrow(() -> eventService.deleteEvent(101L));

		verify(eventMemberRoleRepository).deleteAll(anyList());
		verify(eventRepository).delete(event);
	}
}