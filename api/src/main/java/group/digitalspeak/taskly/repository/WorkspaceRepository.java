package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Workspace;

@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {

	@Query("SELECT w FROM Workspace w JOIN w.members m WHERE m.user.id = :userId")
	List<Workspace> findByMember(@Param("userId") UUID userId);

	@Query("SELECT w FROM Workspace w WHERE LOWER(w.name) LIKE LOWER(CONCAT('%', :name, '%'))")
	List<Workspace> findByNameContainingIgnoreCase(@Param("name") String name);

	Optional<Workspace> findByCreatorId(UUID creatorId);

	Optional<Workspace> findByName(String workspaceName);
}
