package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Task;
import group.digitalspeak.taskly.model.entity.View;
import group.digitalspeak.taskly.model.entity.enums.ViewType;

public interface IViewService {
	View createView(UUID spaceId, UUID creatorId, View view);

	View updateView(UUID id, View view);

	void deleteView(UUID id);

	View getViewById(UUID id);

	List<View> getAllViewsBySpace(UUID spaceId);

	List<View> getViewsByType(UUID spaceId, ViewType type);

	List<Task> getTasksForView(UUID viewId);
}
