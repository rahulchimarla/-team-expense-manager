package com.example.team_expense_manager.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.team_expense_manager.entity.Settlement;
import com.example.team_expense_manager.enums.SettlementStatus;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {

	List<Settlement> findByEventId(Long eventId);

	List<Settlement> findByFromUserId(Long userId);

	List<Settlement> findByToUserId(Long userId);

	List<Settlement> findByEventIdAndStatus(Long eventId, SettlementStatus status);

	// Retrieve all event settlements, newest first
	List<Settlement> findByEventIdOrderByCreatedAtDesc(Long eventId);

	// Retrieve settlements by status, newest first
	List<Settlement> findByEventIdAndStatusOrderByCreatedAtDesc(Long eventId, SettlementStatus status);
}