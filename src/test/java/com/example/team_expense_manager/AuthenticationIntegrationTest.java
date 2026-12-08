package com.example.team_expense_manager;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.team_expense_manager.entity.RoleEntity;
import com.example.team_expense_manager.enums.Role;
import com.example.team_expense_manager.repository.RoleRepository;
import com.example.team_expense_manager.service.EmailService;

@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private RoleRepository roleRepository;

	@MockitoBean
	private EmailService emailService;

	@Test
	void shouldRegisterUserAndLoginSuccessfully() throws Exception {

		// Step 1: Initialize USER role
		if (roleRepository.findByName(Role.USER).isEmpty()) {

			RoleEntity userRole = new RoleEntity();
			userRole.setName(Role.USER);

			roleRepository.save(userRole);
		}

		// Step 2: Register a new user
		String registrationRequest = """
				{
				    "fullName": "Rahul Test",
				    "email": "rahul.integration@example.com",
				    "password": "Rahul@12345",
				    "phoneNumber": "9876543210"
				}
				""";

		mockMvc.perform(
				post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content(registrationRequest))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.fullName").value("Rahul Test"))
				.andExpect(jsonPath("$.email").value("rahul.integration@example.com"));

		// Step 3: Login using registered credentials
		String loginRequest = """
				{
				    "email": "rahul.integration@example.com",
				    "password": "Rahul@12345"
				}
				""";

		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(loginRequest))
				.andExpect(status().isOk()).andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer")).andExpect(jsonPath("$.expiresIn").value(86400000))
				.andExpect(jsonPath("$.userId").isNumber()).andExpect(jsonPath("$.fullName").value("Rahul Test"))
				.andExpect(jsonPath("$.email").value("rahul.integration@example.com"));
	}

	@Test
	void shouldRejectLoginWithInvalidPassword() throws Exception {

		String loginRequest = """
				{
				    "email": "rahul.integration@example.com",
				    "password": "WrongPassword123"
				}
				""";

		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(loginRequest))
				.andExpect(status().isUnauthorized());
	}
}