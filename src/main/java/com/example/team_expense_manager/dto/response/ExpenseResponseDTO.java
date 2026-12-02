package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.example.team_expense_manager.enums.ExpenseCategory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ExpenseResponseDTO {

	private Long id;

	private String description;

	private BigDecimal amount;

	private ExpenseCategory category;

	private LocalDate expenseDate;

	private Long eventId;

	private String eventName;

	private Long paidById;

	private String paidByName;

	private LocalDateTime createdAt;
}