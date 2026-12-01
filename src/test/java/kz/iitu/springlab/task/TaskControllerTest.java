// LAB12 Sembai Aida IT1-2406-IS | Task 5: @WebMvcTest + MockMvc (+ Task 9 added tests)
package kz.iitu.springlab.task;

import kz.iitu.springlab.config.SecurityConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(SecurityConfiguration.class)   // use the real security rules of the application
@DisplayName("LAB12 Sembai Aida IT1-2406-IS | TaskController web layer tests")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean   // mock-bean mechanism of Spring Boot 3.4+ (replaces deprecated @MockBean)
    private TaskService taskService;

    private final LocalDateTime createdAt = LocalDateTime.of(2026, 12, 1, 10, 0, 30);

    @Test
    @DisplayName("GET /api/tasks returns 200 and a JSON list of tasks")
    void getAllTasks() throws Exception {
        when(taskService.findAll()).thenReturn(List.of(
                new Task(1L, "Write unit tests", false, createdAt),
                new Task(2L, "Write slice tests", true, createdAt)));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Write unit tests"))
                .andExpect(jsonPath("$[1].completed").value(true));
    }

    @Test
    @DisplayName("GET /api/tasks/{id} returns 200 and the task fields")
    void getTaskById() throws Exception {
        when(taskService.findById(1L)).thenReturn(new Task(1L, "Write unit tests", false, createdAt));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Write unit tests"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.createdAt").value("2026-12-01T10:00:30"));
    }

    @Test
    @DisplayName("GET /api/tasks/{id} returns 404 when the task does not exist")
    void getMissingTaskReturns404() throws Exception {
        when(taskService.findById(99L)).thenThrow(new TaskNotFoundException(99L));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Task with id 99 not found"));
    }

    @Test
    @DisplayName("POST /api/tasks returns 201, Location header and the created task")
    void createTask() throws Exception {
        when(taskService.create("Write unit tests"))
                .thenReturn(new Task(1L, "Write unit tests", false, createdAt));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Write unit tests"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Write unit tests"))
                .andExpect(jsonPath("$.completed").value(false));
    }

    @Test
    @DisplayName("POST /api/tasks with a blank title returns 400 and does not call the service")
    void createTaskWithBlankTitleReturns400() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("title: title must not be blank"));

        verify(taskService, never()).create(anyString());
    }

    // ===== LAB12 Task 9: tests added for controller code that was not covered =====

    @Test
    @DisplayName("Task 9: PATCH /api/tasks/{id} updates the completion status and returns 200")
    void updateCompletedStatus() throws Exception {
        when(taskService.updateCompleted(1L, true))
                .thenReturn(new Task(1L, "Write unit tests", true, createdAt));

        mockMvc.perform(patch("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"completed": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    @DisplayName("Task 9: DELETE /api/tasks/{id} returns 204 No Content")
    void deleteTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());

        verify(taskService).delete(1L);
    }

    @Test
    @DisplayName("Task 9: DELETE /api/tasks/{id} returns 404 when the task does not exist")
    void deleteMissingTaskReturns404() throws Exception {
        doThrow(new TaskNotFoundException(99L)).when(taskService).delete(99L);

        mockMvc.perform(delete("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Task with id 99 not found"));
    }
}