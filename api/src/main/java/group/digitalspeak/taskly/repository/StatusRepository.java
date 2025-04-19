package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Status;
import group.digitalspeak.taskly.model.entity.enums.StatusType;

@Repository
public interface StatusRepository extends JpaRepository<Status, UUID> {
	List<Status> findBySpaceId(UUID spaceId);

	List<Status> findBySpaceIdAndType(UUID spaceId, StatusType type);

	List<Status> findBySpaceIdOrderByOrderIndexAsc(UUID spaceId);
}