package group.digitalspeak.taskly.service;

import group.digitalspeak.taskly.model.entity.User;

public interface IAuthService {
	User authenticate(String email, String password);

	void requestPasswordReset(String email);

	void resetPassword(String token, String newPassword);

	String generateAuthToken(User user);
}
