package kz.iitu.testinglab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "spring.datasource.url=jdbc:h2:mem:httpdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
    }
)
class TaskHttpTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldCreateTaskOverHttp() {
        ResponseEntity<Task> response =
            restTemplate.postForEntity(
                "/api/tasks",
                Map.of("title", "HTTP test task"),
                Task.class
            );

        assertEquals(HttpStatus.CREATED,
            response.getStatusCode());

        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());

        assertEquals("HTTP test task",
            response.getBody().getTitle());
    }

    @Test
    void shouldReadTaskOverHttp() {
        Task created = restTemplate.postForObject(
            "/api/tasks",
            Map.of("title", "Read task"),
            Task.class
        );

        assertNotNull(created);

        ResponseEntity<Task> response =
            restTemplate.getForEntity(
                "/api/tasks/" + created.getId(),
                Task.class
            );

        assertEquals(HttpStatus.OK,
            response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals("Read task",
            response.getBody().getTitle());
    }
}

