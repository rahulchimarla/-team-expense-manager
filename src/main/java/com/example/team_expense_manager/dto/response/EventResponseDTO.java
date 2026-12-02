package com.example.team_expense_manager.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EventResponseDTO {

    private Long id;

    private String eventName;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDateTime createdAt;

    private int totalMembers;

    private int totalExpenses;
}