package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.TimeEntry;
import group.digitalspeak.taskly.model.entity.TimeTracking;

public interface ITimeTrackingService {
	TimeTracking startTimeTracking(UUID taskId, UUID userId);

	TimeTracking stopTimeTracking(UUID trackingId);

	TimeEntry createTimeEntry(UUID trackingId, TimeEntry entry);

	TimeEntry updateTimeEntry(UUID entryId, TimeEntry entry);

	void deleteTimeEntry(UUID entryId);

	List<TimeTracking> getTimeTrackingsForTask(UUID taskId);

	List<TimeTracking> getTimeTrackingsForUser(UUID userId);

	Long getTotalTimeSpentOnTask(UUID taskId);
}
