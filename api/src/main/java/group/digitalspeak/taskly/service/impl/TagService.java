package group.digitalspeak.taskly.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import group.digitalspeak.taskly.dto.request.TagReq;
import group.digitalspeak.taskly.dto.response.TagResp;
import group.digitalspeak.taskly.mapper.TagMapper;
import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.Tag;
import group.digitalspeak.taskly.repository.TagRepository;
import group.digitalspeak.taskly.service.ISpaceService;
import group.digitalspeak.taskly.service.ITagService;

@Service
public class TagService implements ITagService {

	@Autowired
	private TagRepository repository;

	@Autowired
	private TagMapper mapper;

	@Autowired
	private ISpaceService spaceService;

	@Override
	public Tag getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tag not found"));
	}

	@Override
	public TagResp createTag(TagReq dto) {
		Space space = spaceService.getById(dto.getSpaceId());

		Tag tag = mapper.dtoToEntity(dto);
		tag.setSpace(space);

		return mapper.entityToDto(repository.save(tag));
	}

	@Override
	public TagResp updateTag(UUID id, TagReq dto) {
		Tag existingTag = getById(id);

		Tag updatedData = mapper.dtoToEntity(dto);

		updatedData.setId(existingTag.getId());

		Tag updatedTask = repository.save(updatedData);
		return mapper.entityToDto(updatedTask);
	}

	@Override
	public void deleteTag(UUID id) {
		Tag existingTag = getById(id);

		repository.delete(existingTag);

	}

	@Override
	public TagResp getTagById(UUID id) {
		return mapper.entityToDto(getById(id));
	}

	@Override
	public List<TagResp> getByNameContainingIgnoreCase(String name) {
		return mapper.entitiesToDto(repository.findByNameContainingIgnoreCase(name));
	}

	@Override
	public List<TagResp> getBySpaceIdAndNameContainingIgnoreCase(UUID spaceId, String name) {
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

	@Override
	public List<TagResp> getBySpaceId(UUID spaceId) {
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

}
