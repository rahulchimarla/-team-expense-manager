package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SettlementDashboardAnalyticsResponse {

	private int totalSettlementCount;

	private int pendingSettlementCount;

	private int completedSettlementCount;

	private BigDecimal totalSettlementAmount;

	private BigDecimal averageSettlementAmount;

	private BigDecimal largestSettlementAmount;

	private BigDecimal smallestSettlementAmount;

	private BigDecimal completionPercentage;

	private BigDecimal pendingPercentage;
}