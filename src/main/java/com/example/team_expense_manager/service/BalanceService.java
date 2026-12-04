package com.example.team_expense_manager.service;

import com.example.team_expense_manager.dto.response.EventBalanceResponse;
import com.example.team_expense_manager.dto.response.UserBalanceResponse;

public interface BalanceService {

	EventBalanceResponse getEventBalances(Long eventId);

	UserBalanceResponse getUserBalance(Long eventId, Long userId);

}