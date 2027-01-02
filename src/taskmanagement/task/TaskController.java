package taskmanagement.task;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import taskmanagement.security.CustomUserDetails;
import taskmanagement.task.dto.*;

import java.util.List;

@RestController()
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping()
    public TaskResponse createTask(@AuthenticationPrincipal CustomUserDetails ud,
            @Valid @RequestBody TaskRequest taskRequest) {
        return taskService.create(ud.getId(), taskRequest);
    }

    @GetMapping()
    public List<TasksResponse> getTasks(@RequestParam(required = false) String author,
            @RequestParam(required = false) String assignee) {
        return taskService.getAll(author, assignee);
    }

    @PatchMapping("/{taskId}")
    @PreAuthorize("@taskAuthorization.isAuthorOrAssignee(#taskId, principal.id)")
    public TaskResponse updateTask(@PathVariable Long taskId,
            @RequestBody TaskUpdateRequest taskUpdateRequest) {
        return taskService.update(taskId, taskUpdateRequest);
    }

    @PatchMapping("/{taskId}/assign")
    @PreAuthorize("@taskAuthorization.isAuthor(#taskId, principal.id)")
    public TaskResponse assignTask(@PathVariable Long taskId,
            @Valid @RequestBody TaskAssignRequest taskAssignRequest) {
        return taskService.assign(taskId, taskAssignRequest.assignee());
    }

    @PatchMapping("/{taskId}/status")
    @PreAuthorize("@taskAuthorization.isAuthor(#taskId, principal.id)")
    public TaskResponse updateTaskStatus(@PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateStatusRequest taskUpdateStatusRequest) {
        return taskService.updateStatus(taskId, taskUpdateStatusRequest.status());
    }

    @DeleteMapping("/{taskId}")
    @PreAuthorize("@taskAuthorization.isAuthor(#taskId, principal.id)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long taskId) {
        taskService.delete(taskId);
    }
}
