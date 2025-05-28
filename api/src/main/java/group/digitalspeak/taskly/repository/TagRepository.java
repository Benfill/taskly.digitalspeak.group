package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.Tag;

@Repository
public interface TagRepository extends JpaRepository<Tag, UUID> {
	List<Tag> findBySpaceId(UUID spaceId);

	List<Tag> findByNameContainingIgnoreCase(String name);

	List<Tag> findBySpaceIdAndNameContainingIgnoreCase(UUID spaceId, String name);

	Optional<Tag> findByNameAndSpace(String urgentTagName, Space space);
}
