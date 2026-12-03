package com.example.team_expense_manager.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserUpdateRequestDTO {

	@NotBlank(message = "Full name is required")
	@Size(max = 100, message = "Full name cannot exceed 100 characters")
	private String fullName;

	@NotBlank(message = "Email is required")
	@Email(message = "Please enter a valid email address")
	@Size(max = 150, message = "Email cannot exceed 150 characters")
	private String email;

	@Size(max = 15, message = "Phone number cannot exceed 15 characters")
	private String phoneNumber;
}