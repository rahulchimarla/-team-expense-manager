package com.example.team_expense_manager.service;

import com.example.team_expense_manager.dto.request.LoginRequestDTO;
import com.example.team_expense_manager.dto.response.LoginResponseDTO;

public interface AuthenticationService {

	LoginResponseDTO login(LoginRequestDTO loginRequestDTO);

}