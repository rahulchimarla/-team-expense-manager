package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserBalanceResponse {

	private Long userId;

	private String userName;

	private BigDecimal totalPaid;

	private BigDecimal totalShare;

	private BigDecimal netBalance;

	private String status;

}