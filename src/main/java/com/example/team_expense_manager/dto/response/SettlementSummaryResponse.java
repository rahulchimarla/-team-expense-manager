package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SettlementSummaryResponse {

	private Long eventId;

	private String eventName;

	private Long totalSettlementCount;

	private Long pendingSettlementCount;

	private Long completedSettlementCount;

	private BigDecimal totalSettlementAmount;

	private BigDecimal pendingSettlementAmount;

	private BigDecimal completedSettlementAmount;
}