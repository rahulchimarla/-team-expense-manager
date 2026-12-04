package com.example.team_expense_manager.service;

import java.util.List;


import com.example.team_expense_manager.dto.request.ExpenseRequestDTO;
import com.example.team_expense_manager.dto.response.ExpenseResponseDTO;

public interface ExpenseService {

	ExpenseResponseDTO createExpense(ExpenseRequestDTO expenseRequestDTO);

	ExpenseResponseDTO getExpenseById(Long id);

	List<ExpenseResponseDTO> getAllExpenses();

	List<ExpenseResponseDTO> getExpensesByEvent(Long eventId);

	List<ExpenseResponseDTO> getExpensesByUser(Long userId);

	ExpenseResponseDTO updateExpense(Long id, ExpenseRequestDTO expenseRequestDTO);

	void deleteExpense(Long id);
	
}