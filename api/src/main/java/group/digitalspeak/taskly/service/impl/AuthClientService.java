package group.digitalspeak.taskly.service.impl;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import group.digitalspeak.taskly.exception.ServiceException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import group.digitalspeak.taskly.dto.auth.AuthResponseDTO;
import group.digitalspeak.taskly.dto.auth.RegisterRequestDTO;
import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import group.digitalspeak.taskly.dto.response.GlobalResp;
import group.digitalspeak.taskly.exception.AuthenticationException;
import group.digitalspeak.taskly.mapper.UserMapper;
import group.digitalspeak.taskly.model.entity.User;
import group.digitalspeak.taskly.service.IAuthClientService;
import group.digitalspeak.taskly.service.IUserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class AuthClientService implements IAuthClientService {

	private static final Logger logger = LoggerFactory.getLogger(AuthClientService.class);

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private IUserService userService;

	@Autowired
	private UserMapper userMapper;

	@Value("${app.auth.service.url:http://localhost:8081}")
	private String authServiceUrl;

	@Override
	public GlobalResp login(String email, String password, HttpServletResponse response) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			Map<String, String> requestBody = Map.of("email", email, "password", password);
			HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

			AuthResponseDTO authResponse = restTemplate.postForObject(authServiceUrl + "/api/auth/login", request,
					AuthResponseDTO.class);

			if (authResponse != null && authResponse.getToken() != null) {
				// Set the token in a secure HTTP-only cookie
				Cookie cookie = new Cookie("jwt", authResponse.getToken());
				cookie.setHttpOnly(true);
				cookie.setSecure(true); // Use true in production with HTTPS
				cookie.setPath("/");
				cookie.setMaxAge((int) Duration.between(Instant.now(), authResponse.getExpiresAt()).getSeconds());
				response.addCookie(cookie);
			}

			return GlobalResp.builder().message("User logged successfully").build();

		} catch (HttpClientErrorException ex) {
			logger.error("Login failed: {}", ex.getResponseBodyAsString());
			throw new AuthenticationException("Invalid credentials or account not found");
		} catch (Exception ex) {
			logger.error("An error occurred during login", ex);
			throw new ServiceException("Authentication service: " + ex.getMessage());
		}
	}

	@Override
	public UserResponseDTO register(RegisterRequestDTO registerRequest) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<RegisterRequestDTO> request = new HttpEntity<>(registerRequest, headers);

			return restTemplate.postForObject(authServiceUrl + "/api/auth/register", request, UserResponseDTO.class);
		} catch (DataIntegrityViolationException e) {
			logger.error("Duplicate email registration attempt: {}", registerRequest.getEmail());
			throw new ServiceException("Email already exists or other constraint violation.");
		} catch (HttpClientErrorException | HttpServerErrorException ex) {

			String errorBody = ex.getResponseBodyAsString();
			logger.error("Registration failed: {}", errorBody);

			// Try extracting the "message" from the JSON response
			String errorMessage = "Registration failed";
			try {
				ObjectMapper mapper = new ObjectMapper();
				JsonNode root = mapper.readTree(errorBody);
				errorMessage = root.path("message").asText("Registration failed");
			} catch (Exception parseEx) {
				logger.warn("Failed to parse error message", parseEx);
			}

			throw new ServiceException(errorMessage);
		} catch (Exception ex) {
			logger.error("An error occurred during registration", ex);
			throw new ServiceException("Registration service: " + ex.getMessage());
		}
	}

	@Override
	public void requestPasswordReset(String email) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			Map<String, String> requestBody = Map.of("email", email);
			HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

			restTemplate.postForObject(authServiceUrl + "/api/auth/request-reset-password", request, Void.class);
		} catch (HttpClientErrorException ex) {
			logger.error("Request password reset failed: {}", ex.getResponseBodyAsString());
			throw new ServiceException("Password reset request failed");
		} catch (Exception ex) {
			logger.error("An error occurred during password reset request", ex);
			throw new ServiceException("Password reset service unavailable");
		}
	}

	@Override
	public void resetPassword(String token, String newPassword) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			Map<String, String> requestBody = Map.of("token", token, "newPassword", newPassword);
			HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

			restTemplate.postForObject(authServiceUrl + "/api/auth/reset-password", request, Void.class);
		} catch (HttpClientErrorException ex) {
			logger.error("Reset password failed: {}", ex.getResponseBodyAsString());
			throw new ServiceException("Password reset failed");
		} catch (Exception ex) {
			logger.error("An error occurred during password reset", ex);
			throw new ServiceException("Password reset service unavailable");
		}
	}

	@Override
	public UUID getCurrentUserId() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			throw new IllegalStateException("No authenticated user found");
		}

		Object principal = authentication.getPrincipal();
		if (principal instanceof UUID) {
			return (UUID) principal;
		}

		throw new IllegalStateException("Unexpected principal type: " + principal.getClass().getName());
	}

	// Add this to your AuthClientService
	@Override
	public UUID validateTokenAndGetUserId(String token) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.set("Authorization", "Bearer " + token);
			headers.setContentType(MediaType.APPLICATION_JSON);

			HttpEntity<String> request = new HttpEntity<>(headers);

			ResponseEntity<UUID> response = restTemplate.exchange(authServiceUrl + "/api/auth/validate-token",
					HttpMethod.GET, request, UUID.class);

			return response.getBody();
		} catch (Exception e) {
			logger.error("Error validating token", e);
			throw new AuthenticationException("Invalid token");
		}
	}

	@Override
	public UserResponseDTO getCurrentUser() {
		User user = userService.getUserById(getCurrentUserId());
		return userMapper.entityToDto(user);
	}

}