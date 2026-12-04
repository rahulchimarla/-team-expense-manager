package com.example.team_expense_manager.service;

import com.example.team_expense_manager.dto.response.EventDashboardResponse;

public interface DashboardService {

	EventDashboardResponse getEventDashboard(Long eventId);

}