package com.example.team_expense_manager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.team_expense_manager.dto.request.ExpenseRequestDTO;
import com.example.team_expense_manager.dto.response.ExpenseResponseDTO;
import com.example.team_expense_manager.service.ExpenseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

	private final ExpenseService expenseService;

	public ExpenseController(ExpenseService expenseService) {
		this.expenseService = expenseService;
	}

	// Create a new expense
	@PostMapping
	public ResponseEntity<ExpenseResponseDTO> createExpense(@Valid @RequestBody ExpenseRequestDTO expenseRequestDTO) {

		ExpenseResponseDTO response = expenseService.createExpense(expenseRequestDTO);

		return new ResponseEntity<>(response, HttpStatus.CREATED);
	}

	// Get expense by ID
	@GetMapping("/{id}")
	public ResponseEntity<ExpenseResponseDTO> getExpenseById(@PathVariable Long id) {

		ExpenseResponseDTO response = expenseService.getExpenseById(id);

		return ResponseEntity.ok(response);
	}

	// Get all expenses
	@GetMapping
	public ResponseEntity<List<ExpenseResponseDTO>> getAllExpenses() {

		List<ExpenseResponseDTO> expenses = expenseService.getAllExpenses();

		return ResponseEntity.ok(expenses);
	}

	// Get expenses by event
	@GetMapping("/event/{eventId}")
	public ResponseEntity<List<ExpenseResponseDTO>> getExpensesByEvent(@PathVariable Long eventId) {

		List<ExpenseResponseDTO> expenses = expenseService.getExpensesByEvent(eventId);

		return ResponseEntity.ok(expenses);
	}

	// Get expenses by user
	@GetMapping("/user/{userId}")
	public ResponseEntity<List<ExpenseResponseDTO>> getExpensesByUser(@PathVariable Long userId) {

		List<ExpenseResponseDTO> expenses = expenseService.getExpensesByUser(userId);

		return ResponseEntity.ok(expenses);
	}

	// Update an existing expense
	@PutMapping("/{id}")
	public ResponseEntity<ExpenseResponseDTO> updateExpense(@PathVariable Long id,
			@Valid @RequestBody ExpenseRequestDTO expenseRequestDTO) {

		ExpenseResponseDTO response = expenseService.updateExpense(id, expenseRequestDTO);

		return ResponseEntity.ok(response);
	}

	// Delete an expense
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {

		expenseService.deleteExpense(id);

		return ResponseEntity.noContent().build();
	}
}