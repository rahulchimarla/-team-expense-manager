package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SettlementAnalyticsResponse {

    private Long eventId;

    private String eventName;

    private Long totalSettlementCount;

    private Long pendingSettlementCount;

    private Long completedSettlementCount;

    private BigDecimal totalSettlementAmount;

    private BigDecimal pendingSettlementAmount;

    private BigDecimal completedSettlementAmount;

    private BigDecimal averageSettlementAmount;

    private BigDecimal largestSettlementAmount;

    private BigDecimal smallestSettlementAmount;

    private BigDecimal completionPercentage;

    private BigDecimal pendingPercentage;
}