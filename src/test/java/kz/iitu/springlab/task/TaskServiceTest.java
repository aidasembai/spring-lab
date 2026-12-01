// LAB12 Sembai Aida IT1-2406-IS | Task 3-4: JUnit 5 + Mockito unit tests
package kz.iitu.springlab.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LAB12 Sembai Aida IT1-2406-IS | TaskService unit tests")
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;   // Mockito test double instead of a real database

    private TaskService taskService;
    private Task existingTask;

    @BeforeEach
    void setUp() {
        // shared setup: fresh service and test data before every test
        taskService = new TaskService(taskRepository);
        existingTask = new Task(1L, "Write unit tests", false, LocalDateTime.of(2026, 12, 1, 10, 0));
    }

    @Test
    @DisplayName("create() saves a new task and returns the saved task")
    void createSavesNewTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(existingTask);

        Task result = taskService.create("  Write unit tests  ");

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Write unit tests", result.getTitle());

        // verify that save(...) was called and check what was passed to it
        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());
        Task passedToSave = captor.getValue();
        assertAll(
                () -> assertNull(passedToSave.getId()),
                () -> assertEquals("Write unit tests", passedToSave.getTitle()),
                () -> assertFalse(passedToSave.isCompleted()),
                () -> assertNotNull(passedToSave.getCreatedAt())
        );
    }

    @Test
    @DisplayName("findById() returns an existing task")
    void findByIdReturnsExistingTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));

        Task result = taskService.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Write unit tests", result.getTitle());
        verify(taskRepository).findById(1L);
    }

    @Test
    @DisplayName("findById() throws TaskNotFoundException when repository returns Optional.empty()")
    void findByIdThrowsWhenTaskDoesNotExist() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        TaskNotFoundException ex = assertThrows(TaskNotFoundException.class,
                () -> taskService.findById(99L));

        assertEquals("Task with id 99 not found", ex.getMessage());
        verify(taskRepository).findById(99L);
    }

    @Test
    @DisplayName("updateCompleted() changes the completion status and saves the task")
    void updateCompletedChangesStatus() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(existingTask)).thenReturn(existingTask);

        Task result = taskService.updateCompleted(1L, true);

        assertTrue(result.isCompleted());
        verify(taskRepository).findById(1L);
        verify(taskRepository).save(existingTask);
    }

    @Test
    @DisplayName("updateCompleted() throws TaskNotFoundException and does not save when task does not exist")
    void updateCompletedThrowsWhenTaskDoesNotExist() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.updateCompleted(99L, true));

        verify(taskRepository, never()).save(any(Task.class));
    }
}
