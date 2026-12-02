package com.example.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.team_expense_manager.entity.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    // Find expenses belonging to an event
    List<Expense> findByEventId(Long eventId);

    // Find expenses paid by a particular user
    List<Expense> findByPaidById(Long userId);
}