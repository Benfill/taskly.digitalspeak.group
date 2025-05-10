package com.service.auth.security.service;

import java.security.Key;
import java.util.Date;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtTokenProvider {

	@Value("${auth.jwt.secret}")
	private String jwtSecret;

	@Value("${auth.jwt.expiration}")
	private long jwtExpirationMs;

	public String generateToken(Authentication authentication, UUID applicationId) {
		String authorities = authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
				.collect(Collectors.joining(","));

		return Jwts.builder().setSubject(authentication.getName()).claim("appId", applicationId.toString())
				.claim("auth", authorities).setIssuedAt(new Date())
				.setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
				.signWith(getSigningKey(), SignatureAlgorithm.HS256).compact();
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token);
			return true;
		} catch (Exception e) {
			// Log token validation error
		}
		return false;
	}

	public String getEmailFromToken(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public Date getExpirationDateFromToken(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	public UUID getApplicationIdFromToken(String token) {
		Claims claims = extractAllClaims(token);
		return UUID.fromString(claims.get("appId", String.class));
	}

	private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(getSigningKey()).build().parseClaimsJws(token).getBody();
	}

	private Key getSigningKey() {
		// Ensure secret is properly base64 encoded
		byte[] keyBytes = java.util.Base64.getDecoder().decode(jwtSecret);
		return Keys.hmacShaKeyFor(keyBytes);
	}
}