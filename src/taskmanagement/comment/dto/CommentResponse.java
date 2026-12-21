package taskmanagement.comment.dto;

import taskmanagement.comment.Comment;

public record CommentResponse(
        String id,
        String task_id,
        String text,
        String author
) {
    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId().toString(),
                comment.getTask().getId().toString(),
                comment.getText(),
                comment.getAuthor().getEmail()
        );
    }
}
