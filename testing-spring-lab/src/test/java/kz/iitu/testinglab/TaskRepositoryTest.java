package kz.iitu.testinglab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository repository;

    @Test
    void shouldSaveAndRetrieveTasks() {
        Task first = new Task("First task");
        Task second = new Task("Second task");
        second.setCompleted(true);

        repository.saveAllAndFlush(List.of(first, second));

        List<Task> tasks = repository.findAll();

        assertEquals(2, tasks.size());

        Task saved = repository.findById(first.getId())
            .orElseThrow();

        assertEquals("First task", saved.getTitle());
        assertFalse(saved.isCompleted());
        assertNotNull(saved.getCreatedAt());

        Task completed = repository.findById(second.getId())
            .orElseThrow();

        assertEquals("Second task", completed.getTitle());
        assertTrue(completed.isCompleted());
    }

    @Test
    void shouldFindTasksByCompletion() {
        Task first = new Task("Incomplete task");
        Task second = new Task("Completed task");
        second.setCompleted(true);

        repository.saveAllAndFlush(List.of(first, second));

        List<Task> completed = repository.findByCompleted(true);
        List<Task> incomplete = repository.findByCompleted(false);

        assertEquals(1, completed.size());
        assertEquals("Completed task", completed.get(0).getTitle());

        assertEquals(1, incomplete.size());
        assertEquals("Incomplete task", incomplete.get(0).getTitle());
    }
}
