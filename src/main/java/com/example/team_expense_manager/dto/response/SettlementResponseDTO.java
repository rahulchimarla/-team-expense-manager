package com.example.team_expense_manager.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.team_expense_manager.enums.SettlementStatus;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SettlementResponseDTO {

	private Long id;

	private Long eventId;
	private String eventName;

	private Long fromUserId;
	private String fromUserName;

	private Long toUserId;
	private String toUserName;

	private BigDecimal amount;

	private SettlementStatus status;

	private LocalDateTime createdAt;
	private LocalDateTime completedAt;
}