package taskmanagement.comment;

import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import taskmanagement.comment.dto.CommentRequest;
import taskmanagement.comment.dto.CommentResponse;
import taskmanagement.security.CustomUserDetails;

import java.util.List;

@RestController
@RequestMapping("api/tasks/{taskId}/comments")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    public CommentResponse createComment(@AuthenticationPrincipal CustomUserDetails ud,
                                         @PathVariable Long taskId,
                                         @Valid @RequestBody CommentRequest commentRequest) {
        return commentService.create(taskId, ud.getId(), commentRequest.text());
    }

    @GetMapping
    public List<CommentResponse> getComments(@PathVariable Long taskId) {
        return commentService.getAll(taskId);
    }
}
