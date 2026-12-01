// LAB12 Sembai Aida IT1-2406-IS | Task 2: repository
package kz.iitu.springlab.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // custom query, will be tested in Task 6
    List<Task> findByCompleted(boolean completed);
}