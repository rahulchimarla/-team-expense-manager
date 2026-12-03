package com.example.team_expense_manager.service;

import java.util.List;

import com.example.team_expense_manager.dto.request.UserRequestDTO;
import com.example.team_expense_manager.dto.request.UserUpdateRequestDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;

public interface UserService {

	// Register a new user
	UserResponseDTO registerUser(UserRequestDTO userRequestDTO);

	// Get user by ID
	UserResponseDTO getUserById(Long id);

	// Get all users
	List<UserResponseDTO> getAllUsers();

	// Update existing user
	UserResponseDTO updateUser(Long id, UserUpdateRequestDTO userUpdateRequestDTO);

	// Delete existing user
	void deleteUser(Long id);
}