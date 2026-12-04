package com.example.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.team_expense_manager.dto.response.UserExpenseSplitResponse;
import com.example.team_expense_manager.service.ExpenseSplitService;

@RestController
@RequestMapping("/api/expense-splits")
public class UserExpenseSplitController {

	private final ExpenseSplitService expenseSplitService;

	public UserExpenseSplitController(ExpenseSplitService expenseSplitService) {

		this.expenseSplitService = expenseSplitService;
	}

	// Retrieve all expense splits assigned to a user

	@GetMapping("/user/{userId}")
	public ResponseEntity<List<UserExpenseSplitResponse>> getUserExpenseSplits(@PathVariable Long userId) {

		List<UserExpenseSplitResponse> response = expenseSplitService.getUserExpenseSplits(userId);

		return ResponseEntity.ok(response);
	}
}