package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExpenseCategoryAnalyticsResponse {

	private String category;

	private int expenseCount;

	private BigDecimal totalAmount;

	private BigDecimal percentage;
}