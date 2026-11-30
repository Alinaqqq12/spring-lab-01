package kz.iitu.testinglab;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    public record CreateTaskRequest(
        @NotBlank String title
    ) {}

    public record UpdateTaskRequest(
        @NotNull Boolean completed
    ) {}

    @GetMapping
    public List<Task> findAll() {
        return service.findAll();
    }

    @GetMapping("/paged")
    public Page<Task> findPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "Invalid page or size"
            );
        }

        if (!Set.of("id", "title", "completed", "createdAt")
                .contains(sort)) {
            throw new IllegalArgumentException(
                "Invalid sort field"
            );
        }

        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {
            throw new IllegalArgumentException(
                "Invalid sort direction"
            );
        }

        Sort ordering = Sort.by(
            Sort.Direction.fromString(direction), sort
        );

        return service.findAll(
            PageRequest.of(page, size, ordering)
        );
    }

    @GetMapping("/{id}")
    public Task findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(
            @Valid @RequestBody CreateTaskRequest request) {
        return service.create(request.title());
    }

    @PatchMapping("/{id}")
    public Task updateCompleted(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request) {
        return service.updateCompleted(id, request.completed());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleNotFound(
            NoSuchElementException exception) {
        return Map.of("error", exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleBadRequest(
            IllegalArgumentException exception) {
        return Map.of("error", exception.getMessage());
    }
}
