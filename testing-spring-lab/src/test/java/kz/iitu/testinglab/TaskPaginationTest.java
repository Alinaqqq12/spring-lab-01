package kz.iitu.testinglab;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:paginationdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class TaskPaginationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.save(new Task("Charlie"));
        repository.save(new Task("Alpha"));
        repository.save(new Task("Bravo"));
    }

    @Test
    void shouldReturnFirstPage() throws Exception {
        mockMvc.perform(get("/api/tasks/paged")
                .param("page", "0")
                .param("size", "2")
                .param("sort", "title")
                .param("direction", "asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.content[0].title").value("Alpha"))
            .andExpect(jsonPath("$.content[1].title").value("Bravo"))
            .andExpect(jsonPath("$.totalElements").value(3))
            .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void shouldReturnLastPage() throws Exception {
        mockMvc.perform(get("/api/tasks/paged")
                .param("page", "1")
                .param("size", "2")
                .param("sort", "title"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].title").value("Charlie"));
    }

    @Test
    void shouldSortDescending() throws Exception {
        mockMvc.perform(get("/api/tasks/paged")
                .param("sort", "title")
                .param("direction", "desc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].title").value("Charlie"))
            .andExpect(jsonPath("$.content[2].title").value("Alpha"));
    }

    @Test
    void shouldReturnEmptyPage() throws Exception {
        mockMvc.perform(get("/api/tasks/paged")
                .param("page", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void shouldReturnEmptyDatabase() throws Exception {
        repository.deleteAll();

        mockMvc.perform(get("/api/tasks/paged"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void shouldRejectNegativePage() throws Exception {
        mockMvc.perform(get("/api/tasks/paged")
                .param("page", "-1"))
            .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "101"})
    void shouldRejectInvalidSize(String size) throws Exception {
        mockMvc.perform(get("/api/tasks/paged")
                .param("size", size))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidSort() throws Exception {
        mockMvc.perform(get("/api/tasks/paged")
                .param("sort", "unknown"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidDirection() throws Exception {
        mockMvc.perform(get("/api/tasks/paged")
                .param("direction", "wrong"))
            .andExpect(status().isBadRequest());
    }
}

