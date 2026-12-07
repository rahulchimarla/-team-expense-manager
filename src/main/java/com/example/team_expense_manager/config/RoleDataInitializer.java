package com.example.team_expense_manager.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.team_expense_manager.entity.RoleEntity;
import com.example.team_expense_manager.enums.Role;
import com.example.team_expense_manager.repository.RoleRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RoleDataInitializer implements CommandLineRunner {

	private final RoleRepository roleRepository;

	@Override
	public void run(String... args) {

		for (Role role : Role.values()) {

			if (roleRepository.findByName(role).isEmpty()) {

				RoleEntity roleEntity = new RoleEntity();
				roleEntity.setName(role);

				roleRepository.save(roleEntity);
			}
		}

		System.out.println("Role initialization completed.");
	}
}