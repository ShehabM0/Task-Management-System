package taskmanagement.task;

import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import taskmanagement.task.dto.TaskRequest;
import taskmanagement.user.User;
import taskmanagement.user.UserRepository;

import java.util.List;
import java.util.Locale;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public Task create(Long uid, TaskRequest taskRequest) {
        User user = userRepository.findById(uid).orElseThrow(() -> new UsernameNotFoundException("User not found"));

        String title = taskRequest.title().trim(),
                description = taskRequest.description().trim();

        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus("CREATED");

        user.addTask(task);

        return taskRepository.save(task);
    }

    public List<Task> getAll(String email) {
        return (email == null) ?
                taskRepository.findAll(Sort.by(Sort.Direction.DESC, "id")) :
                taskRepository.findAllByAuthor_EmailOrderByIdDesc(email.trim().toLowerCase(Locale.ROOT));
    }
}
