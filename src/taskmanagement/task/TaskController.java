package taskmanagement.task;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TaskController {
    @GetMapping("/api/tasks")
    public List<Object> getTasks() {
        return List.of();
    }
}
