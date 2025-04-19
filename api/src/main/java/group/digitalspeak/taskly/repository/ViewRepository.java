package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.View;
import group.digitalspeak.taskly.model.entity.enums.ViewType;

@Repository
public interface ViewRepository extends JpaRepository<View, UUID> {
	List<View> findBySpaceId(UUID spaceId);

	List<View> findByCreatorId(UUID creatorId);

	List<View> findBySpaceIdAndType(UUID spaceId, ViewType type);

	List<View> findByNameContainingIgnoreCase(String name);
}
