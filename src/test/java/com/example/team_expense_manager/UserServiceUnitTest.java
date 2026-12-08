package com.example.team_expense_manager;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.team_expense_manager.dto.request.UserRequestDTO;
import com.example.team_expense_manager.dto.request.UserUpdateRequestDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;
import com.example.team_expense_manager.entity.RoleEntity;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.entity.UserGlobalRole;
import com.example.team_expense_manager.enums.Role;
import com.example.team_expense_manager.exception.DuplicateResourceException;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.ExpenseRepository;
import com.example.team_expense_manager.repository.RoleRepository;
import com.example.team_expense_manager.repository.UserGlobalRoleRepository;
import com.example.team_expense_manager.repository.UserRepository;
import com.example.team_expense_manager.service.EmailService;
import com.example.team_expense_manager.service.EventAuthorizationService;
import com.example.team_expense_manager.service.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
class UserServiceUnitTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private ExpenseRepository expenseRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private EventAuthorizationService eventAuthorizationService;

	@Mock
	private RoleRepository roleRepository;

	@Mock
	private UserGlobalRoleRepository userGlobalRoleRepository;

	@Mock
	private EmailService emailService;

	@InjectMocks
	private UserServiceImpl userService;

	private UserRequestDTO userRequestDTO;

	@BeforeEach
	void setUp() {

		userRequestDTO = new UserRequestDTO();

		userRequestDTO.setFullName("Rahul");
		userRequestDTO.setEmail("rahul@example.com");
		userRequestDTO.setPassword("Password123");
		userRequestDTO.setPhoneNumber("9876543210");
	}

	@Test
	void testRegisterUserSuccessfully() {

		when(userRepository.existsByEmail("rahul@example.com")).thenReturn(false);

		when(passwordEncoder.encode("Password123")).thenReturn("hashedPassword");

		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			user.setId(1L);
			return user;
		});

		RoleEntity roleEntity = new RoleEntity();
		roleEntity.setId(1L);
		roleEntity.setName(Role.USER);

		when(roleRepository.findByName(Role.USER)).thenReturn(Optional.of(roleEntity));

		UserResponseDTO response = userService.registerUser(userRequestDTO);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Rahul", response.getFullName());
		assertEquals("rahul@example.com", response.getEmail());

		verify(userRepository).save(any(User.class));
		verify(userGlobalRoleRepository).save(any(UserGlobalRole.class));
		verify(emailService).sendEmail(eq("rahul@example.com"), anyString(), anyString());
	}

	@Test
	void testRegisterUserWithDuplicateEmail() {

		when(userRepository.existsByEmail("rahul@example.com")).thenReturn(true);

		assertThrows(DuplicateResourceException.class, () -> userService.registerUser(userRequestDTO));

		verify(userRepository, never()).save(any(User.class));
		verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
	}

	@Test
	void testRegisterUserWhenRoleNotFound() {

		when(userRepository.existsByEmail("rahul@example.com")).thenReturn(false);

		when(passwordEncoder.encode("Password123")).thenReturn("hashedPassword");

		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			user.setId(1L);
			return user;
		});

		when(roleRepository.findByName(Role.USER)).thenReturn(Optional.empty());

		assertThrows(IllegalStateException.class, () -> userService.registerUser(userRequestDTO));

		verify(userGlobalRoleRepository, never()).save(any(UserGlobalRole.class));

		verify(emailService, never()).sendEmail(anyString(), anyString(), anyString());
	}

	@Test
	void testRegisterUserWhenWelcomeEmailFails() {

		when(userRepository.existsByEmail("rahul@example.com")).thenReturn(false);

		when(passwordEncoder.encode("Password123")).thenReturn("hashedPassword");

		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			user.setId(1L);
			return user;
		});

		RoleEntity roleEntity = new RoleEntity();
		roleEntity.setId(1L);
		roleEntity.setName(Role.USER);

		when(roleRepository.findByName(Role.USER)).thenReturn(Optional.of(roleEntity));

		doThrow(new org.springframework.mail.MailSendException("Email server unavailable")).when(emailService)
				.sendEmail(anyString(), anyString(), anyString());

		UserResponseDTO response = userService.registerUser(userRequestDTO);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("rahul@example.com", response.getEmail());

		verify(userRepository).save(any(User.class));
		verify(userGlobalRoleRepository).save(any(UserGlobalRole.class));
		verify(emailService).sendEmail(anyString(), anyString(), anyString());
	}

	@Test
	void testGetUserByIdSuccessfully() {

		User user = new User();
		user.setId(1L);
		user.setFullName("Rahul");
		user.setEmail("rahul@example.com");
		user.setPhoneNumber("9876543210");

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);

		when(userRepository.findById(1L)).thenReturn(Optional.of(user));

		UserResponseDTO response = userService.getUserById(1L);

		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Rahul", response.getFullName());
		assertEquals("rahul@example.com", response.getEmail());
	}

	@Test
	void testGetAnotherUsersProfile() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);

		assertThrows(org.springframework.security.access.AccessDeniedException.class,
				() -> userService.getUserById(2L));

		verify(userRepository, never()).findById(2L);
	}

	@Test
	void testGetUserByIdWhenUserNotFound() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);

		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(com.example.team_expense_manager.exception.ResourceNotFoundException.class,
				() -> userService.getUserById(1L));
	}

	@Test
	void testGetAllUsersAccessDenied() {

		assertThrows(org.springframework.security.access.AccessDeniedException.class, () -> userService.getAllUsers());

		verify(userRepository, never()).findAll();
	}

	@Test
	void testUpdateUserSuccessfully() {

		User user = new User();
		user.setId(1L);
		user.setFullName("Rahul");
		user.setEmail("rahul@example.com");
		user.setPhoneNumber("9876543210");

		UserUpdateRequestDTO request = new UserUpdateRequestDTO();
		request.setFullName("Rahul Kumar");
		request.setEmail("rahulkumar@example.com");
		request.setPhoneNumber("9876501234");

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(userRepository.findByEmail("rahulkumar@example.com")).thenReturn(Optional.empty());
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

		UserResponseDTO response = userService.updateUser(1L, request);

		assertNotNull(response);
		assertEquals("Rahul Kumar", response.getFullName());
		assertEquals("rahulkumar@example.com", response.getEmail());
		assertEquals("9876501234", response.getPhoneNumber());

		verify(userRepository).save(user);
	}

	@Test
	void testUpdateAnotherUsersProfile() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);

		UserUpdateRequestDTO request = new UserUpdateRequestDTO();
		request.setFullName("Another User");
		request.setEmail("another@example.com");

		assertThrows(org.springframework.security.access.AccessDeniedException.class,
				() -> userService.updateUser(2L, request));

		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void testUpdateUserNotFound() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		UserUpdateRequestDTO request = new UserUpdateRequestDTO();
		request.setFullName("Rahul");
		request.setEmail("rahul@example.com");

		assertThrows(ResourceNotFoundException.class, () -> userService.updateUser(1L, request));

		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void testUpdateUserWithDuplicateEmail() {

		User user = new User();
		user.setId(1L);
		user.setFullName("Rahul");
		user.setEmail("rahul@example.com");

		User anotherUser = new User();
		anotherUser.setId(2L);
		anotherUser.setEmail("another@example.com");

		UserUpdateRequestDTO request = new UserUpdateRequestDTO();
		request.setFullName("Rahul Kumar");
		request.setEmail("another@example.com");

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(userRepository.findByEmail("another@example.com")).thenReturn(Optional.of(anotherUser));

		assertThrows(DuplicateResourceException.class, () -> userService.updateUser(1L, request));

		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void testDeleteUserSuccessfully() {

		User user = new User();
		user.setId(1L);
		user.setFullName("Rahul");
		user.setEmail("rahul@example.com");

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(expenseRepository.existsByPaidById(1L)).thenReturn(false);

		assertDoesNotThrow(() -> userService.deleteUser(1L));

		verify(userRepository).delete(user);
	}

	@Test
	void testDeleteAnotherUsersAccount() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);

		assertThrows(org.springframework.security.access.AccessDeniedException.class, () -> userService.deleteUser(2L));

		verify(userRepository, never()).delete(any(User.class));
	}

	@Test
	void testDeleteUserNotFound() {

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(1L));

		verify(userRepository, never()).delete(any(User.class));
	}

	@Test
	void testDeleteUserWithPaidExpenses() {

		User user = new User();
		user.setId(1L);

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(expenseRepository.existsByPaidById(1L)).thenReturn(true);

		assertThrows(IllegalStateException.class, () -> userService.deleteUser(1L));

		verify(userRepository, never()).delete(any(User.class));
	}

	@Test
	void testDeleteUserBelongingToEvents() {

		User user = new User();
		user.setId(1L);

		@SuppressWarnings("unchecked")
		Set<com.example.team_expense_manager.entity.Event> events = mock(Set.class);

		user.setEvents(events);

		when(eventAuthorizationService.getCurrentUserId()).thenReturn(1L);
		when(userRepository.findById(1L)).thenReturn(Optional.of(user));
		when(expenseRepository.existsByPaidById(1L)).thenReturn(false);
		when(events.isEmpty()).thenReturn(false);

		assertThrows(IllegalStateException.class, () -> userService.deleteUser(1L));

		verify(userRepository, never()).delete(any(User.class));
	}
}