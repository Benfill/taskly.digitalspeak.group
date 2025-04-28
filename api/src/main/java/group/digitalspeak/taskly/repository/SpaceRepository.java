package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import group.digitalspeak.taskly.model.entity.Space;

public interface SpaceRepository extends JpaRepository<Space, UUID> {
	List<Space> findByWorkspaceId(UUID workspaceId);

	List<Space> findByWorkspaceIdAndName(UUID workspaceId, String name);
}
