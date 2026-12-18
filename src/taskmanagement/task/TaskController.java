package taskmanagement.task;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import taskmanagement.security.CustomUserDetails;
import taskmanagement.task.dto.TaskRequest;
import taskmanagement.task.dto.TaskResponse;
import taskmanagement.user.User;

import java.util.List;
import java.util.Locale;

@RestController
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/api/tasks")
    public ResponseEntity<TaskResponse> createTask(@AuthenticationPrincipal CustomUserDetails ud, @Valid @RequestBody TaskRequest taskRequest) {
        Task task = taskService.create(ud.getId(), taskRequest);
        return ResponseEntity.ok(TaskResponse.from(task));
    }

    @GetMapping("/api/tasks")
    public ResponseEntity<List<TaskResponse>> getTasks(@RequestParam(required = false) String author) {
        List<TaskResponse> tasks = taskService.getAll(author).stream().map(TaskResponse::from).toList();
        return ResponseEntity.ok(tasks);
    }
}
