package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MemberExpenseAnalyticsResponse {

	private Long userId;

	private String userName;

	private int expenseCount;

	private BigDecimal totalPaid;

	private BigDecimal contributionPercentage;
}