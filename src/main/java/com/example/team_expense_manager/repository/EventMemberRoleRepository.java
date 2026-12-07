package com.example.team_expense_manager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.team_expense_manager.entity.EventMemberRole;

@Repository
public interface EventMemberRoleRepository extends JpaRepository<EventMemberRole, Long> {

	Optional<EventMemberRole> findByEventIdAndUserId(Long eventId, Long userId);

	List<EventMemberRole> findByEventId(Long eventId);

	List<EventMemberRole> findByUserId(Long userId);
}