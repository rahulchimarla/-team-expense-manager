package com.example.team_expense_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.team_expense_manager.dto.response.EventDashboardResponse;
import com.example.team_expense_manager.service.DashboardService;

@RestController
@RequestMapping("/api/events")
public class DashboardController {

	private final DashboardService dashboardService;

	// Constructor injection
	public DashboardController(DashboardService dashboardService) {
		this.dashboardService = dashboardService;
	}

	// Get dashboard statistics for an event
	@GetMapping("/{eventId}/dashboard")
	public ResponseEntity<EventDashboardResponse> getEventDashboard(@PathVariable Long eventId) {

		EventDashboardResponse response = dashboardService.getEventDashboard(eventId);

		return ResponseEntity.ok(response);
	}
}