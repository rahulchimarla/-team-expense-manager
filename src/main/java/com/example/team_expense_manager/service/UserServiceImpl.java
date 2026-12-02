package com.example.team_expense_manager.service;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.team_expense_manager.dto.request.UserRequestDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.exception.DuplicateResourceException;
import com.example.team_expense_manager.exception.ResourceNotFoundException;
import com.example.team_expense_manager.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;

	private final BCryptPasswordEncoder passwordEncoder;

	public UserServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
		this.passwordEncoder = new BCryptPasswordEncoder();
	}

	// Register user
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

	// Get user by ID
	@Override
	@Transactional(readOnly = true)
	public UserResponseDTO getUserById(Long id) {

		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

		return convertToResponseDTO(user);
	}

	// Get all users
	@Override
	@Transactional(readOnly = true)
	public List<UserResponseDTO> getAllUsers() {

		return userRepository.findAll().stream().map(this::convertToResponseDTO).toList();
	}

	// Convert User entity into UserResponseDTO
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