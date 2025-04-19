package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Folder;

@Repository
public interface FolderRepository extends JpaRepository<Folder, UUID> {
	List<Folder> findBySpaceId(UUID spaceId);

	List<Folder> findBySpaceIdAndNameContainingIgnoreCase(UUID spaceId, String name);
}
