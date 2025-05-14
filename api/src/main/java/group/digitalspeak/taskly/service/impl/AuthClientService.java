package group.digitalspeak.taskly.service.impl;

import java.util.UUID;

import org.hibernate.service.spi.ServiceException;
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
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import group.digitalspeak.taskly.dto.auth.AuthResponseDTO;
import group.digitalspeak.taskly.dto.auth.RegisterRequestDTO;
import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import group.digitalspeak.taskly.exception.AuthenticationException;
import group.digitalspeak.taskly.service.IAuthClientService;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class AuthClientService implements IAuthClientService {

	private static final Logger logger = LoggerFactory.getLogger(AuthClientService.class);

	@Autowired
	private RestTemplate restTemplate;

	@Value("${app.auth.service.url:http://localhost:8081}")
	private String authServiceUrl;

	@Override
	public AuthResponseDTO login(String email, String password) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			String requestBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
			HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

			return restTemplate.postForObject(authServiceUrl + "/api/auth/login", request, AuthResponseDTO.class);
		} catch (HttpClientErrorException ex) {
			logger.error("Login failed: {}", ex.getResponseBodyAsString());
			throw new AuthenticationException("Invalid credentials or account not found");
		} catch (Exception ex) {
			logger.error("An error occurred during login", ex);
			throw new ServiceException("Authentication service unavailable");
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
			throw new ServiceException("Registration service unavailable");
		}
	}

	@Override
	public void requestPasswordReset(String email) {
		try {
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			String requestBody = String.format("{\"email\":\"%s\"}", email);
			HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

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

			String requestBody = String.format("{\"token\":\"%s\", \"newPassword\":\"%s\"}", token, newPassword);
			HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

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
	public UUID getCurrentUserId(ServletRequest servletRequest) {
		try {
			HttpServletRequest httpRequest = (HttpServletRequest) servletRequest;

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);

			// Copy Authorization header if it exists
			String authorizationHeader = httpRequest.getHeader("Authorization");

			logger.warn("token: " + authorizationHeader);

			if (authorizationHeader != null) {
				headers.set("Authorization", authorizationHeader);
			}

			HttpEntity<String> request = new HttpEntity<>(headers);

			ResponseEntity<UUID> response = restTemplate.exchange(authServiceUrl + "/api/auth/me", HttpMethod.GET,
					request, UUID.class);

			UUID userId = response.getBody();
			if (userId == null) {
				logger.error("Retrieved null user ID from auth service");
				throw new AuthenticationException("Unable to identify current user");
			}

			return userId;

		} catch (Exception e) {
			logger.error("Error while retrieving current user ID", e);
			throw new AuthenticationException("Unable to identify current user");
		}
	}

}