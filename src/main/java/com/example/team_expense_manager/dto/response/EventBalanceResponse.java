package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventBalanceResponse {

	private Long eventId;

	private String eventName;

	private BigDecimal totalExpenseAmount;

	private List<UserBalanceResponse> memberBalances;

}