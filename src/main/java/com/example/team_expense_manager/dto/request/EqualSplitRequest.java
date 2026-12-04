package com.example.team_expense_manager.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EqualSplitRequest {

	@NotNull(message = "Participant IDs are required")
	@NotEmpty(message = "At least one participant is required")
	private List<Long> userIds;
}