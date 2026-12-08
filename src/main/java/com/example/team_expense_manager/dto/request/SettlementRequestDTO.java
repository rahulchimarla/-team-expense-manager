package com.example.team_expense_manager.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SettlementRequestDTO {

	@NotNull(message = "Payer user ID is required")
	@Positive(message = "Payer user ID must be greater than zero")
	private Long fromUserId;

	@NotNull(message = "Receiver user ID is required")
	@Positive(message = "Receiver user ID must be greater than zero")
	private Long toUserId;

	@NotNull(message = "Settlement amount is required")
	@DecimalMin(value = "0.01", message = "Settlement amount must be greater than zero")
	@Digits(integer = 10, fraction = 2, message = "Settlement amount must have at most 2 decimal places")
	private BigDecimal amount;
}