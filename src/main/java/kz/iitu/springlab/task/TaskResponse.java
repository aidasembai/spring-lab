// LAB12 Sembai Aida IT1-2406-IS | Task 2: response DTO
package kz.iitu.springlab.task;

import java.time.LocalDateTime;

public record TaskResponse(Long id, String title, boolean completed, LocalDateTime createdAt) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(task.getId(), task.getTitle(), task.isCompleted(), task.getCreatedAt());
    }
}