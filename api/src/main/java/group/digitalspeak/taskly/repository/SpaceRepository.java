package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import group.digitalspeak.taskly.model.entity.Space;
import group.digitalspeak.taskly.model.entity.Workspace;

public interface SpaceRepository extends JpaRepository<Space, UUID> {
	List<Space> findByWorkspaceId(UUID workspaceId);

	List<Space> findByWorkspaceIdAndName(UUID workspaceId, String name);

	Optional<Space> findByNameAndWorkspace(String spaceName, Workspace workspace);
}
