package com.example.team_expense_manager.dto.request;

import java.util.List;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateExpenseSplitRequest {

	@NotEmpty(message = "At least one participant is required")
	@Valid
	private List<CustomSplitParticipantRequest> participants;
}