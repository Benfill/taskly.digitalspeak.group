package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Tag;
import group.digitalspeak.taskly.model.entity.Task;

public interface ITagService {
	Tag createTag(UUID spaceId, Tag tag);

	Tag updateTag(UUID id, Tag tag);

	void deleteTag(UUID id);

	Tag getTagById(UUID id);

	List<Tag> getAllTagsBySpace(UUID spaceId);

	List<Task> getTasksWithTag(UUID tagId);
}
