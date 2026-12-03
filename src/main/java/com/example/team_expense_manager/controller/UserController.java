package com.example.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.example.team_expense_manager.dto.request.UserRequestDTO;
import com.example.team_expense_manager.dto.request.UserUpdateRequestDTO;
import com.example.team_expense_manager.dto.response.UserResponseDTO;
import com.example.team_expense_manager.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;

	// Constructor injection
	public UserController(UserService userService) {
		this.userService = userService;
	}

	// Register user
	@PostMapping("/register")
	public ResponseEntity<UserResponseDTO> registerUser(@Valid @RequestBody UserRequestDTO userRequestDTO) {

		UserResponseDTO response = userService.registerUser(userRequestDTO);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// Get user by ID
	@GetMapping("/{id}")
	public ResponseEntity<UserResponseDTO> getUserById(@PathVariable Long id) {

		UserResponseDTO response = userService.getUserById(id);

		return ResponseEntity.ok(response);
	}

	// Get all users
	@GetMapping
	public ResponseEntity<List<UserResponseDTO>> getAllUsers() {

		List<UserResponseDTO> users = userService.getAllUsers();

		return ResponseEntity.ok(users);
	}

	// Update user
	@PutMapping("/{id}")
	public ResponseEntity<UserResponseDTO> updateUser(@PathVariable Long id,
			@Valid @RequestBody UserUpdateRequestDTO userUpdateRequestDTO) {

		UserResponseDTO response = userService.updateUser(id, userUpdateRequestDTO);

		return ResponseEntity.ok(response);
	}

	// Delete user
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteUser(@PathVariable Long id) {

		userService.deleteUser(id);

		return ResponseEntity.noContent().build();
	}
}