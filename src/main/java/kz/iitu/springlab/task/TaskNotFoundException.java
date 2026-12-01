// LAB12 Sembai Aida IT1-2406-IS | Task 2: not-found exception
package kz.iitu.springlab.task;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Task with id " + id + " not found");
    }
}