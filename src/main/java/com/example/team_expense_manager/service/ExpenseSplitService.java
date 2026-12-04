package com.example.team_expense_manager.service;

import java.util.List;

import com.example.team_expense_manager.dto.request.EqualSplitRequest;
import com.example.team_expense_manager.dto.request.CustomSplitRequest;
import com.example.team_expense_manager.dto.request.UpdateExpenseSplitRequest;

import com.example.team_expense_manager.dto.response.EqualSplitResponse;
import com.example.team_expense_manager.dto.response.CustomSplitResponse;
import com.example.team_expense_manager.dto.response.ExpenseSplitResponse;
import com.example.team_expense_manager.dto.response.UserExpenseSplitResponse;

public interface ExpenseSplitService {

	// Equal Expense Splitting

	List<EqualSplitResponse> splitExpenseEqually(Long expenseId, EqualSplitRequest request);

	// Custom Expense Splitting

	List<CustomSplitResponse> splitExpenseCustom(Long expenseId, CustomSplitRequest request);

	// Retrieve Expense Split Details

	List<ExpenseSplitResponse> getExpenseSplits(Long expenseId);

	// Update Expense Splits

	List<ExpenseSplitResponse> updateExpenseSplits(Long expenseId, UpdateExpenseSplitRequest request);

	void deleteExpenseSplits(Long expenseId);

	List<UserExpenseSplitResponse> getUserExpenseSplits(Long userId);

}