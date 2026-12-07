package com.example.team_expense_manager.service;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey signingKey;
	private final long jwtExpiration;

	public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration}") long jwtExpiration) {

		byte[] keyBytes = Decoders.BASE64.decode(secret);

		this.signingKey = Keys.hmacShaKeyFor(keyBytes);
		this.jwtExpiration = jwtExpiration;
	}

	// 1. Generate JWT token
	public String generateToken(UserDetails userDetails) {

		Date currentDate = new Date();

		Date expirationDate = new Date(currentDate.getTime() + jwtExpiration);

		return Jwts.builder().subject(userDetails.getUsername()).issuedAt(currentDate).expiration(expirationDate)
				.signWith(signingKey).compact();
	}

	// 2. Extract username from JWT token
	public String extractUsername(String token) {

		return extractAllClaims(token).getSubject();
	}

	// 3. Extract all claims from JWT token
	private Claims extractAllClaims(String token) {

		return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
	}

	// 4. Validate JWT token
	public boolean isTokenValid(String token, UserDetails userDetails) {

		try {

			Claims claims = extractAllClaims(token);

			String username = claims.getSubject();

			Date expirationDate = claims.getExpiration();

			return username != null && username.equals(userDetails.getUsername()) && expirationDate != null
					&& expirationDate.after(new Date());

		} catch (JwtException | IllegalArgumentException exception) {

			return false;
		}
	}

	// 5. Check token expiration
	private boolean isTokenExpired(String token) {

		Date expirationDate = extractAllClaims(token).getExpiration();

		return expirationDate == null || !expirationDate.after(new Date());
	}
}