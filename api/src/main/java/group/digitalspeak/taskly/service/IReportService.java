package group.digitalspeak.taskly.service;

import java.time.LocalDate;
import java.util.UUID;

import group.digitalspeak.taskly.dto.response.TimeTrackingReport;
import group.digitalspeak.taskly.dto.response.UserActivityReport;
import group.digitalspeak.taskly.dto.response.WorkspaceReport;

public interface IReportService {
	WorkspaceReport generateWorkspaceReport(UUID workspaceId);

	UserActivityReport generateUserActivityReport(UUID userId);

	TimeTrackingReport generateTimeTrackingReport(UUID workspaceId, LocalDate start, LocalDate end);
}