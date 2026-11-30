package kz.iitu.testinglab;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    private TaskService service;
    private Task task;

    @BeforeEach
    void setUp() {
        service = new TaskService(repository);
        task = new Task("Learn Spring Testing");
        task.setId(1L);
    }

    @Test
    void shouldCreateTask() {
        when(repository.save(any(Task.class)))
            .thenAnswer(invocation -> {
                Task saved = invocation.getArgument(0);
                saved.setId(1L);
                return saved;
            });

        Task result = service.create("Learn Spring Testing");

        assertNotNull(result.getId());
        assertNotNull(result.getCreatedAt());
        assertEquals("Learn Spring Testing", result.getTitle());
        assertFalse(result.isCompleted());

        verify(repository).save(any(Task.class));
    }

    @Test
    void shouldFindTaskById() {
        when(repository.findById(1L))
            .thenReturn(Optional.of(task));

        Task result = service.findById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Learn Spring Testing", result.getTitle());

        verify(repository).findById(1L);
    }

    @Test
    void shouldThrowWhenTaskNotFound() {
        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
            () -> service.findById(99L));

        verify(repository).findById(99L);
    }

    @Test
    void shouldUpdateCompletion() {
        when(repository.findById(1L))
            .thenReturn(Optional.of(task));

        when(repository.save(task)).thenReturn(task);

        Task result = service.updateCompleted(1L, true);

        assertTrue(result.isCompleted());

        verify(repository).findById(1L);
        verify(repository).save(task);
    }

    @Test
    void shouldReturnAllTasks() {
        when(repository.findAll())
            .thenReturn(List.of(task, new Task("Second task")));

        List<Task> result = service.findAll();

        assertEquals(2, result.size());

        verify(repository).findAll();
    }

    @Test
    void shouldReturnEmptyList() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(service.findAll().isEmpty());

        verify(repository).findAll();
    }

    @Test
    void shouldDeleteTask() {
        when(repository.findById(1L))
            .thenReturn(Optional.of(task));

        service.delete(1L);

        verify(repository).findById(1L);
        verify(repository).delete(task);
    }

    @Test
    void shouldNotDeleteMissingTask() {
        when(repository.findById(99L))
            .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
            () -> service.delete(99L));

        verify(repository, never()).delete(any(Task.class));
    }
}
