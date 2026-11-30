package kz.iitu.testinglab;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                "Task title must not be empty"
            );
        }

        return repository.save(new Task(title));
    }

    public Task findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new NoSuchElementException(
                "Task not found: " + id
            ));
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Page<Task> findAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Task updateCompleted(Long id, boolean completed) {
        Task task = findById(id);
        task.setCompleted(completed);
        return repository.save(task);
    }

    public void delete(Long id) {
        Task task = findById(id);
        repository.delete(task);
    }
}
