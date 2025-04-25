package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import group.digitalspeak.taskly.model.entity.Workspace;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {
	List<Workspace> findByMember(UUID userId);
}
