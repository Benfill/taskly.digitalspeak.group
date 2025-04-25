package group.digitalspeak.taskly.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.model.entity.User;
import group.digitalspeak.taskly.service.IAuthService;

@Service
public class AuthService implements IAuthService {

	private final UUID TEST_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

	@Override
	public User authenticate(String email, String password) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void requestPasswordReset(String email) {
		// TODO Auto-generated method stub

	}

	@Override
	public void resetPassword(String token, String newPassword) {
		// TODO Auto-generated method stub

	}

	@Override
	public String generateAuthToken(User user) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public UUID getCurrentUserId() {
		// For testing purposes, return a fixed test user ID
		return TEST_USER_ID;
	}

}
