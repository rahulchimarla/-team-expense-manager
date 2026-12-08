package com.example.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.team_expense_manager.dto.response.SettlementSuggestionResponse;
import com.example.team_expense_manager.service.SettlementService;

@RestController
@RequestMapping("/api/events")
public class SettlementController {

	private final SettlementService settlementService;

	public SettlementController(SettlementService settlementService) {
		this.settlementService = settlementService;
	}
	
	@GetMapping("/{eventId}/settlements")
	public ResponseEntity<List<SettlementSuggestionResponse>> calculateSettlements(@PathVariable Long eventId) {

		List<SettlementSuggestionResponse> response = settlementService.calculateSettlements(eventId);

		return ResponseEntity.ok(response);
	}
}