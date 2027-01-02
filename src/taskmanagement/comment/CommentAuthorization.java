package taskmanagement.comment;

import org.springframework.stereotype.Component;
import taskmanagement.comment.exception.CommentRequestNotAuthorizedException;

@Component("commentAuthorization")
public class CommentAuthorization {
    private final CommentRepository commentRepository;

    public CommentAuthorization(CommentRepository commentRepository) {
        this.commentRepository = commentRepository;
    }

    public boolean isAuthor(Long commentId, Long uid) {
        if(commentRepository.existsByIdAndAuthorId(commentId, uid))
            return true;
        throw new CommentRequestNotAuthorizedException("Only the author allowed to access this comment!");
    }
}
