package com.example.team_expense_manager.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.team_expense_manager.entity.UserGlobalRole;

@Repository
public interface UserGlobalRoleRepository extends JpaRepository<UserGlobalRole, Long> {

	List<UserGlobalRole> findByUserId(Long userId);

	Optional<UserGlobalRole> findByUserIdAndRoleName(Long userId, com.example.team_expense_manager.enums.Role role);
}