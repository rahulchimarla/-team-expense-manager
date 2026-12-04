package com.example.team_expense_manager.service;

import java.util.List;

import com.example.team_expense_manager.dto.response.SettlementSuggestionResponse;

public interface SettlementService {

	List<SettlementSuggestionResponse> calculateSettlements(Long eventId);

}