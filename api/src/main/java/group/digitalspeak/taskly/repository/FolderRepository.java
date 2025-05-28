package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Folder;
import group.digitalspeak.taskly.model.entity.Space;

@Repository
public interface FolderRepository extends JpaRepository<Folder, UUID> {
	List<Folder> findBySpaceId(UUID spaceId);

	List<Folder> findBySpaceIdAndNameContainingIgnoreCase(UUID spaceId, String name);

	Optional<Folder> findByNameAndSpaceAndParentIsNull(String rootFolderName, Space space);

	Optional<Folder> findByNameAndSpaceAndParent(String subFolderName, Space space, Folder rootFolder);
}
