package taskmanagement.task;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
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
    public TaskResponse updateTask(@AuthenticationPrincipal CustomUserDetails ud,
            @PathVariable Long taskId,
            @RequestBody TaskUpdateRequest taskUpdateRequest) {
        return taskService.update(ud, taskId, taskUpdateRequest);
    }

    @PatchMapping("/{taskId}/assign")
    public TaskResponse assignTask(@AuthenticationPrincipal CustomUserDetails ud,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskAssignRequest taskAssignRequest) {
        return taskService.assign(ud, taskId, taskAssignRequest.assignee());
    }

    @PatchMapping("/{taskId}/status")
    public TaskResponse updateTaskStatus(@AuthenticationPrincipal CustomUserDetails ud,
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateStatusRequest taskUpdateStatusRequest) {
        return taskService.updateStatus(ud, taskId, taskUpdateStatusRequest.status());
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal CustomUserDetails ud,
            @PathVariable Long taskId) {
        taskService.delete(ud, taskId);
    }
}
