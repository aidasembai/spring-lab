// LAB12 Sembai Aida IT1-2406-IS | Task 6: @DataJpaTest repository slice test
package kz.iitu.springlab.task;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("LAB12 Sembai Aida IT1-2406-IS | TaskRepository JPA slice tests")
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Task openTask;
    private Task doneTask;

    @BeforeEach
    void setUp() {
        openTask = new Task("Write repository tests");
        doneTask = new Task("Configure the project");
        doneTask.setCompleted(true);
    }

    @Test
    @DisplayName("save() persists two tasks and findAll() / findById() retrieve them")
    void saveAndRetrieveTwoTasks() {
        Task savedOpen = taskRepository.save(openTask);
        Task savedDone = taskRepository.save(doneTask);
        entityManager.flush();   // send INSERT statements to the database
        entityManager.clear();   // clear the persistence context -> next reads go to the database

        assertNotNull(savedOpen.getId());
        assertNotNull(savedDone.getId());

        List<Task> all = taskRepository.findAll();
        assertEquals(2, all.size());

        Task loadedOpen = taskRepository.findById(savedOpen.getId()).orElseThrow();
        Task loadedDone = taskRepository.findById(savedDone.getId()).orElseThrow();
        assertAll(
                () -> assertEquals("Write repository tests", loadedOpen.getTitle()),
                () -> assertFalse(loadedOpen.isCompleted()),
                () -> assertNotNull(loadedOpen.getCreatedAt()),
                () -> assertEquals("Configure the project", loadedDone.getTitle()),
                () -> assertTrue(loadedDone.isCompleted())
        );
    }

    @Test
    @DisplayName("custom query findByCompleted() returns only tasks with the given status")
    void findByCompletedReturnsMatchingTasks() {
        taskRepository.save(openTask);
        taskRepository.save(doneTask);
        entityManager.flush();
        entityManager.clear();

        List<Task> completed = taskRepository.findByCompleted(true);
        List<Task> notCompleted = taskRepository.findByCompleted(false);

        assertEquals(1, completed.size());
        assertEquals("Configure the project", completed.get(0).getTitle());
        assertEquals(1, notCompleted.size());
        assertEquals("Write repository tests", notCompleted.get(0).getTitle());
    }

    @Test
    @DisplayName("findById() returns Optional.empty() for a missing id")
    void findByIdReturnsEmptyForMissingId() {
        Optional<Task> result = taskRepository.findById(9999L);

        assertTrue(result.isEmpty());
    }
}