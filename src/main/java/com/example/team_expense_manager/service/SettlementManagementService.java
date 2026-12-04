package com.example.team_expense_manager.service;

import java.util.List;

import com.example.team_expense_manager.dto.request.SettlementRequestDTO;
import com.example.team_expense_manager.dto.response.SettlementAnalyticsResponse;
import com.example.team_expense_manager.dto.response.SettlementResponseDTO;
import com.example.team_expense_manager.dto.response.SettlementSummaryResponse;
import com.example.team_expense_manager.enums.SettlementStatus;

public interface SettlementManagementService {

	SettlementResponseDTO createSettlement(Long eventId, SettlementRequestDTO request);

	List<SettlementResponseDTO> getEventSettlements(Long eventId, SettlementStatus status);

	SettlementResponseDTO getSettlementById(Long settlementId);

	SettlementResponseDTO completeSettlement(Long settlementId);

	void deleteSettlement(Long settlementId);

	SettlementSummaryResponse getSettlementSummary(Long eventId);

	SettlementAnalyticsResponse getSettlementAnalytics(Long eventId);
}