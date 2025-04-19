package group.digitalspeak.taskly.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.TimeEntry;

@Repository
public interface TimeEntryRepository extends JpaRepository<TimeEntry, UUID> {
	List<TimeEntry> findByTimeTrackingId(UUID timeTrackingId);

	List<TimeEntry> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);

	List<TimeEntry> findByEndTimeIsNull();
}
