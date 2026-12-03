package com.example.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.team_expense_manager.entity.Expense;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Get all expenses belonging to an event
    List<Expense> findByEventId(Long eventId);

    // Get all expenses paid by a particular user
    List<Expense> findByPaidById(Long userId);

    // Check whether a user has paid any expenses
    boolean existsByPaidById(Long userId);

	boolean existsByEventId(Long id);
	

}