package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserExpenseSplitResponse {

	private Long splitId;

	private Long expenseId;

	private String expenseDescription;

	private BigDecimal expenseAmount;

	private BigDecimal shareAmount;

	private String category;

	private LocalDate expenseDate;

	private Long eventId;

	private String eventName;
}