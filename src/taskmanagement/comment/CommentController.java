package taskmanagement.comment;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import taskmanagement.comment.dto.CommentRequest;
import taskmanagement.comment.dto.CommentResponse;
import taskmanagement.comment.dto.CommentUpdateRequest;
import taskmanagement.security.CustomUserDetails;

import java.util.List;

@RestController
@RequestMapping("/comments")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/tasks/{taskId}")
    public CommentResponse createComment(@AuthenticationPrincipal CustomUserDetails ud,
            @PathVariable Long taskId,
            @Valid @RequestBody CommentRequest commentRequest) {
        return commentService.create(taskId, ud.getId(), commentRequest.text());
    }

    @GetMapping()
    public List<CommentResponse> getAll() {
        return commentService.getAll();
    }

    @GetMapping("/tasks/{taskId}")
    public List<CommentResponse> getCommentsOfTask(@PathVariable Long taskId) {
        return commentService.getAllOfTask(taskId);
    }

    @PatchMapping("/{commentId}")
    @PreAuthorize("@commentAuthorization.isAuthor(#commentId, principal.id)")
    public CommentResponse update(@PathVariable Long commentId,
            @Valid @RequestBody CommentUpdateRequest commentUpdateRequest) {
        return commentService.update(commentId, commentUpdateRequest.text());
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize("@commentAuthorization.isAuthor(#commentId, principal.id)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long commentId) {
        commentService.delete(commentId);
    }
}
