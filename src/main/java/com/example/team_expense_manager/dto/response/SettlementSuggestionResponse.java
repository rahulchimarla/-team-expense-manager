package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SettlementSuggestionResponse {

	private Long fromUserId;

	private String fromUserName;

	private Long toUserId;

	private String toUserName;

	private BigDecimal amount;
}