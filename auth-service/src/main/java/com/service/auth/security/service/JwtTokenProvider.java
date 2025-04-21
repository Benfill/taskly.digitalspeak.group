package com.service.auth.security.service;

import java.util.Date;
import java.util.UUID;
import java.util.logging.Logger;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;

@Component
public class JwtTokenProvider {
	private static final Logger logger = Logger.getLogger(JwtTokenProvider.class.getName());

	@Value("${app.jwt.secret}")
	private String jwtSecret;

	@Value("${app.jwt.expiration}")
	private long jwtExpiration;

	private SecretKey getSigningKey() {
		byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
		return Keys.hmacShaKeyFor(keyBytes);
	}

	// In JwtTokenProvider.java
	public String generateToken(Authentication authentication, UUID applicationId) {
		return Jwts.builder().setSubject(authentication.getName()).claim("appId", applicationId.toString())
				// ... other claims
				.signWith(getSigningKey(), SignatureAlgorithm.HS512).compact();
	}

	public String getUsernameFromToken(String token) {
		Claims claims = Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
		return claims.getSubject();
	}

	public Date getExpirationDateFromToken(String token) {
		Claims claims = Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token).getPayload();
		return claims.getExpiration();
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);
			return true;
		} catch (SignatureException ex) {
			logger.warning("Invalid JWT signature: " + ex.getMessage());
		} catch (MalformedJwtException ex) {
			logger.warning("Invalid JWT token: " + ex.getMessage());
		} catch (ExpiredJwtException ex) {
			logger.warning("Expired JWT token: " + ex.getMessage());
		} catch (UnsupportedJwtException ex) {
			logger.warning("Unsupported JWT token: " + ex.getMessage());
		} catch (IllegalArgumentException ex) {
			logger.warning("JWT claims string is empty: " + ex.getMessage());
		} catch (JwtException ex) {
			logger.warning("JWT validation failed: " + ex.getMessage());
		}
		return false;
	}
}