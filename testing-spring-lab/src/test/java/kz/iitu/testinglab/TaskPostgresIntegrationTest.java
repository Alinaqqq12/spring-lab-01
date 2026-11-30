package kz.iitu.testinglab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class TaskPostgresIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TaskService service;

    @Autowired
    private TaskRepository repository;

    @Test
    void shouldSaveAndReadTaskInPostgres() {
        assertTrue(postgres.isRunning());

        Task created = service.create("PostgreSQL task");

        assertNotNull(created.getId());

        Task found = repository.findById(created.getId())
            .orElseThrow();

        assertEquals("PostgreSQL task", found.getTitle());
        assertFalse(found.isCompleted());
        assertNotNull(found.getCreatedAt());
    }

    @Test
    void shouldUpdateTaskInPostgres() {
        Task created = service.create("Integration task");

        service.updateCompleted(created.getId(), true);

        Task updated = repository.findById(created.getId())
            .orElseThrow();

        assertTrue(updated.isCompleted());
    }
}
