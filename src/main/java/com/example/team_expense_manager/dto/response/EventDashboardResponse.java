package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventDashboardResponse {

	private Long eventId;
	private String eventName;

	// Member Statistics
	private int totalMembers;

	// Expense Statistics
	private int totalExpenses;
	private BigDecimal totalExpenseAmount;
	private BigDecimal averageExpenseAmount;
	private BigDecimal largestExpenseAmount;
	private BigDecimal smallestExpenseAmount;

	// Expense Category Analytics
	private List<ExpenseCategoryAnalyticsResponse> categoryAnalytics;

	// Member Expense Analytics
	private List<MemberExpenseAnalyticsResponse> memberExpenseAnalytics;

	// Settlement Statistics
	private int totalSettlements;
	private int pendingSettlementCount;
	private int completedSettlementCount;
	private BigDecimal totalSettlementAmount;
	private BigDecimal pendingSettlementAmount;
	private BigDecimal completedSettlementAmount;

	// Settlement Analytics
	private SettlementDashboardAnalyticsResponse settlementAnalytics;

	// Member Balance Information
	private List<UserBalanceResponse> memberBalances;
}