package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.User;

public interface IUserService {
	User createUser(User user);

	User updateUser(UUID id, User user);

	void deleteUser(UUID id);

	User getUserById(UUID id);

	User getUserByEmail(String email);

	List<User> searchUsers(String query);

	List<User> getUsersInWorkspace(UUID workspaceId);

	void changePassword(UUID userId, String newPassword);
}