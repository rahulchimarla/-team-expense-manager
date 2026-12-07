package com.example.team_expense_manager.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.team_expense_manager.entity.RoleEntity;
import com.example.team_expense_manager.enums.Role;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, Long> {

	Optional<RoleEntity> findByName(Role name);

}