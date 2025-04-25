package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.WorkspaceMember;
import group.digitalspeak.taskly.model.entity.enums.WorkspaceRole;

@Repository
public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, UUID> {
	
	@Query("SELECT wm FROM WorkspaceMember wm WHERE wm.workspace.id = :workspaceId")
	List<WorkspaceMember> findByWorkspaceId(@Param("workspaceId") UUID workspaceId);
	
	@Query("SELECT wm FROM WorkspaceMember wm WHERE wm.user.id = :userId")
	List<WorkspaceMember> findByUserId(@Param("userId") UUID userId);
	
	@Query("SELECT wm FROM WorkspaceMember wm WHERE wm.workspace.id = :workspaceId AND wm.user.id = :userId")
	Optional<WorkspaceMember> findByWorkspaceIdAndUserId(
		@Param("workspaceId") UUID workspaceId, 
		@Param("userId") UUID userId
	);
	
	@Query("SELECT wm FROM WorkspaceMember wm WHERE wm.workspace.id = :workspaceId AND wm.role = :role")
	List<WorkspaceMember> findByWorkspaceIdAndRole(
		@Param("workspaceId") UUID workspaceId, 
		@Param("role") WorkspaceRole role
	);
}