package com.example.team_expense_manager.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SettlementRequestDTO {

	@NotNull(message = "Payer user ID is required")
	private Long fromUserId;

	@NotNull(message = "Receiver user ID is required")
	private Long toUserId;

	@NotNull(message = "Settlement amount is required")
	@DecimalMin(value = "0.01", message = "Settlement amount must be greater than zero")
	private BigDecimal amount;
}