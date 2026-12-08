package com.example.team_expense_manager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.team_expense_manager.service.EmailService;

@SpringBootTest
class EmailServiceTest {

	@Autowired
	private EmailService emailService;

	@Value("${spring.mail.username}")
	private String emailAddress;

	@Test
	void testSendEmail() {

		emailService.sendEmail(emailAddress, "Team Expense Manager - Email Test",
				"Congratulations! Your Team Expense Manager email service is working successfully.");

		System.out.println("Test email sent successfully!");
	}
}