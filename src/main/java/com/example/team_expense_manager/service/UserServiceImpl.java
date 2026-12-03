package com.example.team_expense_manager.service;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.request.UserRequestDTO;
import com.example.team_expense_manager.dto.request.UserUpdateRequestDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.exception.DuplicateResourceException;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.ExpenseRepository;
import com.example.team_expense_manager.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final ExpenseRepository expenseRepository;
	private final BCryptPasswordEncoder passwordEncoder;

	public UserServiceImpl(UserRepository userRepository, ExpenseRepository expenseRepository) {

		this.userRepository = userRepository;
		this.expenseRepository = expenseRepository;
		this.passwordEncoder = new BCryptPasswordEncoder();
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

		return convertToResponseDTO(savedUser);
	}

	// 2. Get user by ID
	@Override
	@Transactional(readOnly = true)
	public UserResponseDTO getUserById(Long id) {

		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

		return convertToResponseDTO(user);
	}

	// 3. Get all users
	@Override
	@Transactional(readOnly = true)
	public List<UserResponseDTO> getAllUsers() {

		return userRepository.findAll().stream().map(this::convertToResponseDTO).toList();
	}

	// 4. Update existing user
	@Override
	@Transactional
	public UserResponseDTO updateUser(Long id, UserUpdateRequestDTO userUpdateRequestDTO) {

		// Find existing user
		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

		// Check duplicate email
		userRepository.findByEmail(userUpdateRequestDTO.getEmail())
				.filter(existingUser -> !existingUser.getId().equals(id)).ifPresent(existingUser -> {
					throw new DuplicateResourceException(
							"Email is already registered: " + userUpdateRequestDTO.getEmail());
				});

		// Update profile information
		user.setFullName(userUpdateRequestDTO.getFullName());
		user.setEmail(userUpdateRequestDTO.getEmail());
		user.setPhoneNumber(userUpdateRequestDTO.getPhoneNumber());

		// Save updated user
		User updatedUser = userRepository.save(user);

		return convertToResponseDTO(updatedUser);
	}

	// 5. Delete existing user
	@Override
	@Transactional
	public void deleteUser(Long id) {

		// Find user
		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

		// Check whether user has paid expenses
		if (expenseRepository.existsByPaidById(id)) {
			throw new IllegalStateException("Cannot delete user because the user has paid expenses.");
		}

		// Check whether user belongs to any events
		if (!user.getEvents().isEmpty()) {
			throw new IllegalStateException("Cannot delete user because the user belongs to events. "
					+ "Remove the user from all events first.");
		}

		// Delete user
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