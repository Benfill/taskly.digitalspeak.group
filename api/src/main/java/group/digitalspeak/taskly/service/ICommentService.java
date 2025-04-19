package group.digitalspeak.taskly.service;

import java.util.List;
import java.util.UUID;

import group.digitalspeak.taskly.model.entity.Comment;

public interface ICommentService {
	Comment createComment(UUID taskId, UUID creatorId, Comment comment);

	Comment updateComment(UUID id, Comment comment);

	void deleteComment(UUID id);

	Comment getCommentById(UUID id);

	List<Comment> getAllCommentsForTask(UUID taskId);

	Comment replyToComment(UUID parentCommentId, UUID creatorId, Comment reply);

	List<Comment> getCommentReplies(UUID parentCommentId);
}