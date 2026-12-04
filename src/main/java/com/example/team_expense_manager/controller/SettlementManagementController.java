package com.example.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.team_expense_manager.dto.request.SettlementRequestDTO;
import com.example.team_expense_manager.dto.response.SettlementResponseDTO;
import com.example.team_expense_manager.dto.response.SettlementSummaryResponse;
import com.example.team_expense_manager.dto.response.SettlementAnalyticsResponse;
import com.example.team_expense_manager.enums.SettlementStatus;
import com.example.team_expense_manager.service.SettlementManagementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class SettlementManagementController {

	private final SettlementManagementService settlementManagementService;

	// Constructor injection
	public SettlementManagementController(SettlementManagementService settlementManagementService) {
		this.settlementManagementService = settlementManagementService;
	}

	// 1. Create settlement
	@PostMapping("/events/{eventId}/settlements")
	public ResponseEntity<SettlementResponseDTO> createSettlement(@PathVariable Long eventId,
			@Valid @RequestBody SettlementRequestDTO request) {

		SettlementResponseDTO response = settlementManagementService.createSettlement(eventId, request);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// 2. Get settlements for an event with optional status filtering
	@GetMapping("/events/{eventId}/settlements/records")
	public ResponseEntity<List<SettlementResponseDTO>> getEventSettlements(@PathVariable Long eventId,
			@RequestParam(required = false) SettlementStatus status) {

		List<SettlementResponseDTO> response = settlementManagementService.getEventSettlements(eventId, status);

		return ResponseEntity.ok(response);
	}

	// 3. Get settlement by ID
	@GetMapping("/settlements/{settlementId}")
	public ResponseEntity<SettlementResponseDTO> getSettlementById(@PathVariable Long settlementId) {

		SettlementResponseDTO response = settlementManagementService.getSettlementById(settlementId);

		return ResponseEntity.ok(response);
	}

	// 4. Complete settlement
	@PatchMapping("/settlements/{settlementId}/complete")
	public ResponseEntity<SettlementResponseDTO> completeSettlement(@PathVariable Long settlementId) {

		SettlementResponseDTO response = settlementManagementService.completeSettlement(settlementId);

		return ResponseEntity.ok(response);
	}

	// 5. Delete settlement
	@DeleteMapping("/settlements/{settlementId}")
	public ResponseEntity<String> deleteSettlement(@PathVariable Long settlementId) {

		settlementManagementService.deleteSettlement(settlementId);

		return ResponseEntity.ok("Settlement deleted successfully with ID: " + settlementId);
	}

	// 6. Get settlement summary for an event
	@GetMapping("/events/{eventId}/settlements/summary")
	public ResponseEntity<SettlementSummaryResponse> getSettlementSummary(@PathVariable Long eventId) {

		SettlementSummaryResponse response = settlementManagementService.getSettlementSummary(eventId);

		return ResponseEntity.ok(response);
	}

	// 7. Get settlement analytics for an event
	@GetMapping("/events/{eventId}/settlements/analytics")
	public ResponseEntity<SettlementAnalyticsResponse> getSettlementAnalytics(@PathVariable Long eventId) {

		SettlementAnalyticsResponse response = settlementManagementService.getSettlementAnalytics(eventId);

		return ResponseEntity.ok(response);
	}
}