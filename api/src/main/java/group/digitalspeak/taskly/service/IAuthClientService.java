package group.digitalspeak.taskly.service;

import java.util.UUID;

import group.digitalspeak.taskly.dto.auth.AuthResponseDTO;
import group.digitalspeak.taskly.dto.auth.RegisterRequestDTO;
import group.digitalspeak.taskly.dto.auth.UserResponseDTO;
import jakarta.servlet.ServletRequest;

public interface IAuthClientService {
	AuthResponseDTO login(String email, String password);

	UserResponseDTO register(RegisterRequestDTO registerRequest);

	void requestPasswordReset(String email);

	void resetPassword(String token, String newPassword);

	UUID getCurrentUserId(ServletRequest servletRequest);
}
