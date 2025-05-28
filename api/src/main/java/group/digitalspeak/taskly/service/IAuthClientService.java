package group.digitalspeak.taskly.service;

import java.util.UUID;

import group.digitalspeak.taskly.dto.auth.RegisterRequestDTO;
import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import group.digitalspeak.taskly.dto.response.GlobalResp;
import jakarta.servlet.http.HttpServletResponse;

public interface IAuthClientService {
	GlobalResp login(String email, String password, HttpServletResponse response);

	UserResponseDTO register(RegisterRequestDTO registerRequest);

	void requestPasswordReset(String email);

	void resetPassword(String token, String newPassword);

	UUID getCurrentUserId();

	UserResponseDTO getCurrentUser();

	public UUID validateTokenAndGetUserId(String token);
}
