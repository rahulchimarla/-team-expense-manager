package com.example.team_expense_manager.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CustomSplitParticipantRequest {

	@NotNull(message = "User ID is required")
	@Positive(message = "User ID must be greater than zero")
	private Long userId;

	@NotNull(message = "Share amount is required")
	@Positive(message = "Share amount must be greater than zero")
	@Digits(integer = 10, fraction = 2, message = "Share amount must have at most 2 decimal places")
	private BigDecimal shareAmount;
}