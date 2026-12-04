package com.example.team_expense_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.team_expense_manager.dto.response.EventBalanceResponse;
import com.example.team_expense_manager.dto.response.UserBalanceResponse;
import com.example.team_expense_manager.service.BalanceService;

@RestController
@RequestMapping("/api/events")
public class BalanceController {

	private final BalanceService balanceService;

	public BalanceController(BalanceService balanceService) {
		this.balanceService = balanceService;
	}

	// GET BALANCES OF ALL EVENT MEMBERS
	@GetMapping("/{eventId}/balances")
	public ResponseEntity<EventBalanceResponse> getEventBalances(@PathVariable Long eventId) {

		EventBalanceResponse response = balanceService.getEventBalances(eventId);

		return ResponseEntity.ok(response);
	}

	// GET BALANCE OF ONE USER IN AN EVENT
	@GetMapping("/{eventId}/balances/users/{userId}")
	public ResponseEntity<UserBalanceResponse> getUserBalance(@PathVariable Long eventId, @PathVariable Long userId) {

		UserBalanceResponse response = balanceService.getUserBalance(eventId, userId);

		return ResponseEntity.ok(response);
	}
}