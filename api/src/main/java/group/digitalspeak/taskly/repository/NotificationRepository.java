package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
	List<Notification> findByRecipientId(UUID recipientId);

	List<Notification> findByRecipientIdAndIsRead(UUID recipientId, Boolean isRead);

	List<Notification> findByRelatedTaskId(UUID taskId);

	List<Notification> findByType(String type);
}
