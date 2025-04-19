package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Notification;

public interface INotificationService {
	Notification createNotification(Notification notification);

	void markNotificationAsRead(UUID notificationId);

	void markAllNotificationsAsRead(UUID userId);

	Notification getNotificationById(UUID id);

	List<Notification> getUnreadNotificationsForUser(UUID userId);

	List<Notification> getAllNotificationsForUser(UUID userId);

	void sendTaskAssignmentNotification(UUID taskId, UUID assigneeId);
}
