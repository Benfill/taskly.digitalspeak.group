package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.TimeTracking;

@Repository
public interface TimeTrackingRepository extends JpaRepository<TimeTracking, UUID> {
	List<TimeTracking> findByTaskId(UUID taskId);

	List<TimeTracking> findByUserId(UUID userId);

	List<TimeTracking> findByTaskIdAndUserId(UUID taskId, UUID userId);

	List<TimeTracking> findByEndTimeIsNull();
}