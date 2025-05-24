package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Status;

@Repository
public interface StatusRepository extends JpaRepository<Status, UUID> {
	List<Status> findBySpaceId(UUID spaceId);

	List<Status> findByTypeId(UUID typeId);

	List<Status> findBySpaceIdAndTypeId(UUID spaceId, UUID typeId);

	List<Status> findBySpaceIdOrderByOrderIndexAsc(UUID spaceId);
}