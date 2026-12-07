package com.example.team_expense_manager.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final ExpenseRepository expenseRepository;
	private final PasswordEncoder passwordEncoder;
	private final EventAuthorizationService eventAuthorizationService;
	private final RoleRepository roleRepository;
	private final UserGlobalRoleRepository userGlobalRoleRepository;

	public UserServiceImpl(UserRepository userRepository, ExpenseRepository expenseRepository,
			PasswordEncoder passwordEncoder, EventAuthorizationService eventAuthorizationService,
			RoleRepository roleRepository, UserGlobalRoleRepository userGlobalRoleRepository) {

		this.userRepository = userRepository;
		this.expenseRepository = expenseRepository;
		this.passwordEncoder = passwordEncoder;
		this.eventAuthorizationService = eventAuthorizationService;
		this.roleRepository = roleRepository;
		this.userGlobalRoleRepository = userGlobalRoleRepository;
	}

	// 1. Register a new user
	@Override
	@Transactional
	public UserResponseDTO registerUser(UserRequestDTO userRequestDTO) {

		if (userRepository.existsByEmail(userRequestDTO.getEmail())) {
			throw new DuplicateResourceException("Email is already registered: " + userRequestDTO.getEmail());
		}

		User user = new User();

		user.setFullName(userRequestDTO.getFullName());
		user.setEmail(userRequestDTO.getEmail());
		user.setPhoneNumber(userRequestDTO.getPhoneNumber());

		String hashedPassword = passwordEncoder.encode(userRequestDTO.getPassword());

		user.setPasswordHash(hashedPassword);

		User savedUser = userRepository.save(user);

		// Assign default USER role
		RoleEntity userRole = roleRepository.findByName(Role.USER)
				.orElseThrow(() -> new IllegalStateException("USER role not found in database"));

		UserGlobalRole userGlobalRole = new UserGlobalRole();

		userGlobalRole.setUser(savedUser);
		userGlobalRole.setRole(userRole);

		userGlobalRoleRepository.save(userGlobalRole);

		return convertToResponseDTO(savedUser);
	}

	// 2. Get user by ID - Only own profile
	@Override
	@Transactional(readOnly = true)
	public UserResponseDTO getUserById(Long id) {

		Long currentUserId = eventAuthorizationService.getCurrentUserId();

		if (!currentUserId.equals(id)) {
			throw new AccessDeniedException("You are not authorized to access this user profile");
		}

		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

		return convertToResponseDTO(user);
	}

	// 3. Get all users - Restricted
	@Override
	@Transactional(readOnly = true)
	public List<UserResponseDTO> getAllUsers() {

		throw new AccessDeniedException("Access to the complete user directory is restricted");
	}

	// 4. Update existing user - Only own profile
	@Override
	@Transactional
	public UserResponseDTO updateUser(Long id, UserUpdateRequestDTO userUpdateRequestDTO) {

		Long currentUserId = eventAuthorizationService.getCurrentUserId();

		if (!currentUserId.equals(id)) {
			throw new AccessDeniedException("You are not authorized to update this user profile");
		}

		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

		userRepository.findByEmail(userUpdateRequestDTO.getEmail())
				.filter(existingUser -> !existingUser.getId().equals(id)).ifPresent(existingUser -> {
					throw new DuplicateResourceException(
							"Email is already registered: " + userUpdateRequestDTO.getEmail());
				});

		user.setFullName(userUpdateRequestDTO.getFullName());
		user.setEmail(userUpdateRequestDTO.getEmail());
		user.setPhoneNumber(userUpdateRequestDTO.getPhoneNumber());

		User updatedUser = userRepository.save(user);

		return convertToResponseDTO(updatedUser);
	}

	// 5. Delete existing user - Only own profile
	@Override
	@Transactional
	public void deleteUser(Long id) {

		Long currentUserId = eventAuthorizationService.getCurrentUserId();

		if (!currentUserId.equals(id)) {
			throw new AccessDeniedException("You are not authorized to delete this user account");
		}

		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

		if (expenseRepository.existsByPaidById(id)) {
			throw new IllegalStateException("Cannot delete user because the user has paid expenses.");
		}

		if (!user.getEvents().isEmpty()) {
			throw new IllegalStateException("Cannot delete user because the user belongs to events. "
					+ "Remove the user from all events first.");
		}

		userRepository.delete(user);
	}

	// 6. Convert User entity into UserResponseDTO
	private UserResponseDTO convertToResponseDTO(User user) {

		UserResponseDTO response = new UserResponseDTO();

		response.setId(user.getId());
		response.setFullName(user.getFullName());
		response.setEmail(user.getEmail());
		response.setPhoneNumber(user.getPhoneNumber());
		response.setCreatedAt(user.getCreatedAt());

		return response;
	}
}