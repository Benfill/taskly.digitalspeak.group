package group.digitalspeak.taskly.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import group.digitalspeak.taskly.model.entity.Comment;

@Repository
public interface CommentRepository extends JpaRepository<Comment, UUID> {
	List<Comment> findByTaskId(UUID taskId);

	List<Comment> findByCreatorId(UUID creatorId);

	List<Comment> findByParentId(UUID parentId);

	List<Comment> findByTaskIdOrderByCreatedAtDesc(UUID taskId);
}
