package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.model.entity.User;
import group.digitalspeak.taskly.service.IUserService;

@Service
public class UserService implements IUserService {

	@Override
	public User createUser(User user) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public User updateUser(UUID id, User user) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void deleteUser(UUID id) {
		// TODO Auto-generated method stub

	}

	@Override
	public User getUserById(UUID id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public User getUserByEmail(String email) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<User> searchUsers(String query) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<User> getUsersInWorkspace(UUID workspaceId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void changePassword(UUID userId, String newPassword) {
		// TODO Auto-generated method stub

	}

}
