package taskmanagement.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByOrderByIdDesc();
    List<Task> findAllByAuthorEmailOrderByIdDesc(String authorEmail);
    List<Task> findAllByAssigneeEmailOrderByIdDesc(String assigneeEmail);
    List<Task> findAllByAuthorEmailAndAssigneeEmailOrderByIdDesc(String authorEmail, String assigneeEmail);

    boolean existsByIdAndAuthorId(Long id, Long authorId);
    boolean existsByIdAndAuthorIdOrIdAndAssigneeId(Long id, Long authorId,
                                                   Long id_, Long assigneeId);
}
