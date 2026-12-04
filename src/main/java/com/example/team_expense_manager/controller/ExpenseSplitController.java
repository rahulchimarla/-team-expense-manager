package com.example.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.team_expense_manager.dto.request.EqualSplitRequest;
import com.example.team_expense_manager.dto.request.CustomSplitRequest;
import com.example.team_expense_manager.dto.request.UpdateExpenseSplitRequest;

import com.example.team_expense_manager.dto.response.EqualSplitResponse;
import com.example.team_expense_manager.dto.response.CustomSplitResponse;
import com.example.team_expense_manager.dto.response.ExpenseSplitResponse;

import com.example.team_expense_manager.service.ExpenseSplitService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseSplitController {

	private final ExpenseSplitService expenseSplitService;

	public ExpenseSplitController(ExpenseSplitService expenseSplitService) {
		this.expenseSplitService = expenseSplitService;
	}

	// Equal Expense Splitting

	@PostMapping("/{expenseId}/split/equal")
	public ResponseEntity<List<EqualSplitResponse>> splitExpenseEqually(@PathVariable Long expenseId,
			@Valid @RequestBody EqualSplitRequest request) {

		List<EqualSplitResponse> response = expenseSplitService.splitExpenseEqually(expenseId, request);

		return ResponseEntity.ok(response);
	}

	// Custom Expense Splitting

	@PostMapping("/{expenseId}/split/custom")
	public ResponseEntity<List<CustomSplitResponse>> splitExpenseCustom(@PathVariable Long expenseId,
			@Valid @RequestBody CustomSplitRequest request) {

		List<CustomSplitResponse> response = expenseSplitService.splitExpenseCustom(expenseId, request);

		return ResponseEntity.ok(response);
	}

	// Retrieve Expense Split Details

	@GetMapping("/{expenseId}/splits")
	public ResponseEntity<List<ExpenseSplitResponse>> getExpenseSplits(@PathVariable Long expenseId) {

		List<ExpenseSplitResponse> response = expenseSplitService.getExpenseSplits(expenseId);

		return ResponseEntity.ok(response);
	}

	// Update Expense Splits

	@PutMapping("/{expenseId}/splits")
	public ResponseEntity<List<ExpenseSplitResponse>> updateExpenseSplits(@PathVariable Long expenseId,
			@Valid @RequestBody UpdateExpenseSplitRequest request) {

		List<ExpenseSplitResponse> response = expenseSplitService.updateExpenseSplits(expenseId, request);

		return ResponseEntity.ok(response);
	}
	// Delete All Expense Splits

	@DeleteMapping("/{expenseId}/splits")
	public ResponseEntity<String> deleteExpenseSplits(@PathVariable Long expenseId) {

		expenseSplitService.deleteExpenseSplits(expenseId);

		return ResponseEntity.ok("All split records deleted successfully for expense ID: " + expenseId);
	}
}