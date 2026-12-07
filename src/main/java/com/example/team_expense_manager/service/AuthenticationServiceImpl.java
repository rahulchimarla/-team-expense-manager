package com.example.team_expense_manager.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.team_expense_manager.dto.request.LoginRequestDTO;
import com.example.team_expense_manager.dto.response.LoginResponseDTO;
import com.example.team_expense_manager.entity.User;
import com.example.team_expense_manager.repository.UserRepository;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {

	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final long jwtExpiration;

	public AuthenticationServiceImpl(AuthenticationManager authenticationManager, UserRepository userRepository,
			JwtService jwtService, @Value("${jwt.expiration}") long jwtExpiration) {

		this.authenticationManager = authenticationManager;
		this.userRepository = userRepository;
		this.jwtService = jwtService;
		this.jwtExpiration = jwtExpiration;
	}

	@Override
	public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {

		// 1. Authenticate email and password
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequestDTO.getEmail(), loginRequestDTO.getPassword()));

		// 2. Retrieve authenticated user's email
		String email = authentication.getName();

		// 3. Fetch user details from database
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

		// 4. Generate JWT token
		String token = jwtService.generateToken(
				(org.springframework.security.core.userdetails.UserDetails) authentication.getPrincipal());

		// 5. Prepare login response
		LoginResponseDTO response = new LoginResponseDTO();

		response.setToken(token);
		response.setTokenType("Bearer");
		response.setExpiresIn(jwtExpiration);
		response.setUserId(user.getId());
		response.setFullName(user.getFullName());
		response.setEmail(user.getEmail());

		return response;
	}
}