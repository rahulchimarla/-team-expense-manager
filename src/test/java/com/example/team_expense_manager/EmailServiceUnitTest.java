package com.example.team_expense_manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.example.team_expense_manager.service.EmailService;

@ExtendWith(MockitoExtension.class)
class EmailServiceUnitTest {

	@Mock
	private JavaMailSender mailSender;

	@InjectMocks
	private EmailService emailService;

	@Test
	void testSendEmail() {

		String to = "test@example.com";
		String subject = "Unit Test Email";
		String body = "Email service unit testing successful.";

		emailService.sendEmail(to, subject, body);

		ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);

		verify(mailSender).send(captor.capture());

		SimpleMailMessage message = captor.getValue();

		assertEquals(to, message.getTo()[0]);
		assertEquals(subject, message.getSubject());
		assertEquals(body, message.getText());
	}
}