package group.digitalspeak.taskly.service;

import java.util.List;

import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.Task;
import group.digitalspeak.taskly.model.entity.User;
import group.digitalspeak.taskly.model.entity.Workspace;

public interface SearchService {
	List<Workspace> searchWorkspaces(String query);

	List<Space> searchSpaces(String query);

	List<Task> searchTasks(String query);

	List<User> searchUsers(String query);
}