package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.dto.request.TagReq;
import group.digitalspeak.taskly.dto.response.TagResp;
import group.digitalspeak.taskly.model.entity.Tag;

public interface ITagService {
	TagResp createTag(TagReq tag);

	TagResp updateTag(UUID id, TagReq tag);

	void deleteTag(UUID id);

	TagResp getTagById(UUID id);

	List<TagResp> getBySpaceId(UUID spaceId);

	List<TagResp> getByNameContainingIgnoreCase(String name);

	List<TagResp> getBySpaceIdAndNameContainingIgnoreCase(UUID spaceId, String name);

	Tag getById(UUID id);
}
