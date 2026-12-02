package com.example.team_expense_manager.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.AssertTrue;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EventRequestDTO {

	@NotBlank(message = "Event name is required")
	@Size(max = 150, message = "Event name cannot exceed 150 characters")
	private String eventName;

	@Size(max = 500, message = "Description cannot exceed 500 characters")
	private String description;

	@FutureOrPresent(message = "Start date cannot be in the past")
	private LocalDate startDate;

	@FutureOrPresent(message = "End date cannot be in the past")
	private LocalDate endDate;

	@AssertTrue(message = "End date must be after or equal to start date")
	public boolean isDateRangeValid() {

		if (startDate == null || endDate == null) {
			return true;
		}

		return !endDate.isBefore(startDate);
	}
}