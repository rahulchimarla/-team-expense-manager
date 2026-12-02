package com.example.team_expense_manager.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserResponseDTO {

	private Long id;

	private String fullName;

	private String email;

	private String phoneNumber;

	private LocalDateTime createdAt;
}