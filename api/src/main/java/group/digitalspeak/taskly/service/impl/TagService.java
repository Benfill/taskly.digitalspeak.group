package group.digitalspeak.taskly.service.impl;

import jakarta.validation.ValidationException;
import group.digitalspeak.taskly.vallidation.WorkspaceValidation;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import group.digitalspeak.taskly.exception.ResourceNotFoundException;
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

	@Autowired
	private WorkspaceValidation validator;

	@Override
	public Tag getById(UUID id) {
		return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tag not found"));
	}

	@Override
	public TagResp createTag(TagReq dto) {
		Space space = spaceService.getById(dto.getSpaceId());

		validator.requireContributor(space.getWorkspace().getId());
		Tag tag = mapper.dtoToEntity(dto);
		tag.setSpace(space);

		return mapper.entityToDto(repository.save(tag));
	}

	@Override
	public TagResp updateTag(UUID id, TagReq dto) {
		Tag existingTag = getById(id);

		validator.requireContributor(existingTag.getSpace().getWorkspace().getId());

		if (!existingTag.getSpace().getId().equals(dto.getSpaceId())) {
			throw new ValidationException("A tag cannot be moved to another space");
		}

		mapper.updateEntity(dto, existingTag);

		Tag updatedTask = repository.save(existingTag);
		return mapper.entityToDto(updatedTask);
	}

	@Override
	public void deleteTag(UUID id) {
		Tag existingTag = getById(id);

		validator.requireContributor(existingTag.getSpace().getWorkspace().getId());
		repository.delete(existingTag);

	}

	@Override
	public TagResp getTagById(UUID id) {
		Tag tag = getById(id);
		validator.requireMember(tag.getSpace().getWorkspace().getId());
		return mapper.entityToDto(tag);
	}

	@Override
	public List<TagResp> getBySpaceIdAndNameContainingIgnoreCase(UUID spaceId, String name) {
		validator.requireMember(spaceService.getById(spaceId).getWorkspace().getId());
		return mapper.entitiesToDto(repository.findBySpaceIdAndNameContainingIgnoreCase(spaceId, name));
	}

	@Override
	public List<TagResp> getBySpaceId(UUID spaceId) {
		validator.requireMember(spaceService.getById(spaceId).getWorkspace().getId());
		return mapper.entitiesToDto(repository.findBySpaceId(spaceId));
	}

}
