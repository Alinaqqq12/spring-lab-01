package kz.iitu.testinglab;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskServiceCoverageTest {

    private final TaskRepository repository =
        mock(TaskRepository.class);

    private final TaskService service =
        new TaskService(repository);

    @Test
    void shouldRejectNullTitle() {
        assertThrows(IllegalArgumentException.class,
            () -> service.create(null));

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectEmptyTitle() {
        assertThrows(IllegalArgumentException.class,
            () -> service.create(""));

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectBlankTitle() {
        assertThrows(IllegalArgumentException.class,
            () -> service.create("   "));

        verifyNoInteractions(repository);
    }
}
