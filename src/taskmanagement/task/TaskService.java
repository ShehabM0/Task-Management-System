package taskmanagement.task;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import taskmanagement.security.CustomUserDetails;
import taskmanagement.task.dto.TaskRequest;
import taskmanagement.task.dto.TaskResponse;
import taskmanagement.task.dto.TaskUpdateRequest;
import taskmanagement.task.dto.TasksResponse;
import taskmanagement.task.exception.TaskAssignNotAuthorizedException;
import taskmanagement.task.exception.TaskNotFoundException;
import taskmanagement.user.User;
import taskmanagement.user.UserService;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    @Transactional
    public TaskResponse create(Long uid, TaskRequest taskRequest) {
        User user = userService.getById(uid);

        String title = taskRequest.title().trim(),
                description = taskRequest.description().trim();

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);

        user.addTask(task);

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public List<TasksResponse> getAll(String authorEmail, String assigneeEmail) {
        authorEmail = authorEmail == null ? null : authorEmail.trim().toLowerCase(Locale.ROOT);
        assigneeEmail = assigneeEmail == null ? null : assigneeEmail.trim().toLowerCase(Locale.ROOT);

        List<Task> tasks;
        if (authorEmail != null && assigneeEmail != null)
            tasks = taskRepository.findAllByAuthorEmailAndAssigneeEmailOrderByIdDesc(authorEmail, assigneeEmail);
        else if (authorEmail != null)
            tasks = taskRepository.findAllByAuthorEmailOrderByIdDesc(authorEmail);
        else if (assigneeEmail != null)
            tasks = taskRepository.findAllByAssigneeEmailOrderByIdDesc(assigneeEmail);
        else
            tasks = taskRepository.findAllByOrderByIdDesc();

        return tasks.stream().map(TasksResponse::from).toList();
    }

    @Transactional
    public Task getById(Long id) {
        return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException("Task not found!"));
    }

    @Transactional
    public TaskResponse update(CustomUserDetails userDetails, Long taskId, TaskUpdateRequest taskUpdateRequest) {
        Task task = getById(taskId);

        if (!isAuthor(task, userDetails) && !isAssignee(task, userDetails))
            throw new TaskAssignNotAuthorizedException("Only the author or assignee can update task!");

        String newTitle = taskUpdateRequest.title(),
                newDescription = taskUpdateRequest.description();

        if (newTitle != null)
            task.setTitle(newTitle);
        if (newDescription != null)
            task.setDescription(newDescription);

        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse assign(CustomUserDetails userDetails, Long taskId, String assigneeEmail) {
        Task task = getById(taskId);

        if (!isAuthor(task, userDetails))
            throw new TaskAssignNotAuthorizedException("User isn't the author of this task!");

        if (assigneeEmail.equalsIgnoreCase("none"))
            task.setAssignee(null);
        else {
            User assignee = userService.getByEmail(assigneeEmail.trim().toLowerCase(Locale.ROOT));
            task.setAssignee(assignee);
        }

        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(CustomUserDetails userDetails, Long taskId, TaskStatus taskStatus) {
        Task task = getById(taskId);

        if (!isAuthor(task, userDetails) && !isAssignee(task, userDetails))
            throw new TaskAssignNotAuthorizedException("Only the author or assignee can change status!");

        task.setStatus(taskStatus);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(CustomUserDetails userDetails, Long taskId) {
        Task task = getById(taskId);

        if (!isAuthor(task, userDetails) && !isAssignee(task, userDetails))
            throw new TaskAssignNotAuthorizedException("Only the author or assignee can update task!");

        taskRepository.delete(task);
    }

    private boolean isAuthor(Task task, CustomUserDetails userDetails) {
        return Objects.equals(task.getAuthor().getId(), userDetails.getId());
    }

    private boolean isAssignee(Task task, CustomUserDetails userDetails) {
        return task.getAssignee() != null && Objects.equals(task.getAssignee().getId(), userDetails.getId());
    }
}
