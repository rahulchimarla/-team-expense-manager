package com.example.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.team_expense_manager.entity.ExpenseSplit;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {

	List<ExpenseSplit> findByExpenseId(Long expenseId);

	List<ExpenseSplit> findByUserId(Long userId);

	List<ExpenseSplit> findByExpense_Event_Id(Long eventId);

	boolean existsByExpenseId(Long expenseId);

	void deleteByExpenseId(Long expenseId);

}