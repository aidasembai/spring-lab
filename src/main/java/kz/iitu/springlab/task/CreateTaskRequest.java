// LAB12 Sembai Aida IT1-2406-IS | Task 2: create request DTO
package kz.iitu.springlab.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank(message = "title must not be blank")
        @Size(max = 200, message = "title must be at most 200 characters")
        String title) {
}