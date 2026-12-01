// LAB12 Sembai Aida IT1-2406-IS | Task 2: update completion DTO
package kz.iitu.springlab.task;

import jakarta.validation.constraints.NotNull;

public record UpdateCompletedRequest(
        @NotNull(message = "completed must not be null")
        Boolean completed) {
}