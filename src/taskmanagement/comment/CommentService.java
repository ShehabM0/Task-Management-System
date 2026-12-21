package taskmanagement.comment;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import taskmanagement.comment.dto.CommentResponse;
import taskmanagement.task.Task;
import taskmanagement.task.TaskService;
import taskmanagement.user.User;
import taskmanagement.user.UserService;

import java.util.List;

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
    public List<CommentResponse> getAll(Long taskId) {
        taskService.getById(taskId);
        List<Comment> comments = commentRepository.findAllByTaskIdOrderByIdDesc(taskId);
        return comments.stream().map(CommentResponse::from).toList();
    }
}
