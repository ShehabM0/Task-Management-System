package taskmanagement.comment;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import taskmanagement.comment.dto.CommentResponse;
import taskmanagement.comment.exception.CommentNotFoundException;
import taskmanagement.comment.exception.CommentRequestNotAuthorizedException;
import taskmanagement.task.Task;
import taskmanagement.task.TaskService;
import taskmanagement.user.User;
import taskmanagement.user.UserService;

import java.util.List;
import java.util.Objects;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final TaskService taskService;
    private final UserService userService;

    public CommentService(CommentRepository commentRepository, TaskService taskService, UserService userService) {
        this.commentRepository = commentRepository;
        this.taskService = taskService;
        this.userService = userService;
    }

    @Transactional
    public CommentResponse create(Long taskId, Long uid, String text) {
        Task task = taskService.getById(taskId);
        User user = userService.getById(uid);

        Comment comment = new Comment();
        comment.setText(text);
        comment.setAuthor(user);

        task.addComment(comment);

        return CommentResponse.from(commentRepository.save(comment));
    }

    @Transactional
    public List<CommentResponse> getAll() {
        List<Comment> comments = commentRepository.findAll();
        return comments.stream().map(CommentResponse::from).toList();
    }

    @Transactional
    public List<CommentResponse> getAllOfTask(Long taskId) {
        taskService.getById(taskId);
        List<Comment> comments = commentRepository.findAllByTaskIdOrderByIdDesc(taskId);
        return comments.stream().map(CommentResponse::from).toList();
    }

    @Transactional
    public CommentResponse update(Long uid, Long commentId, String text) {
        Comment comment = getById(commentId);

        if (!isAuthor(comment, uid))
            throw new CommentRequestNotAuthorizedException("Only the author can update comment!");

        comment.setText(text);

        return CommentResponse.from(comment);
    }

    @Transactional
    public void delete(Long uid, Long commentId) {
        Comment comment = getById(commentId);

        if (!isAuthor(comment, uid))
            throw new CommentRequestNotAuthorizedException("Only the author can delete comment!");

        commentRepository.delete(comment);
    }

    private Comment getById(Long id) {
        return commentRepository.findById(id).orElseThrow(() -> new CommentNotFoundException("Comment not found!"));
    }

    private boolean isAuthor(Comment comment, Long uid) {
        return Objects.equals(comment.getAuthor().getId(), uid);
    }
}
