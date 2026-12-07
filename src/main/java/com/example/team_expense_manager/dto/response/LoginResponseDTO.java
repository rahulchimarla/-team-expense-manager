package com.example.team_expense_manager.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginResponseDTO {

	private String token;

	private String tokenType;

	private long expiresIn;

	private Long userId;

	private String fullName;

	private String email;
}