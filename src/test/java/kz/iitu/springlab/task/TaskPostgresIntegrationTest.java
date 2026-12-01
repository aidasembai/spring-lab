// LAB12 Sembai Aida IT1-2406-IS | Task 8: integration test with Testcontainers PostgreSQL
package kz.iitu.springlab.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Task 8: full Spring Boot application context + real PostgreSQL in a disposable Docker container.
 * @ServiceConnection replaces spring.datasource.* (H2 from application.properties) with the URL,
 * user and password of the container, so the test does not need a locally installed PostgreSQL.
 * The container gets a random host port and is removed after the tests.
 */
@SpringBootTest
@Testcontainers
@DisplayName("LAB12 Sembai Aida IT1-2406-IS | Task integration test with Testcontainers PostgreSQL")
class TaskPostgresIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("application context uses the PostgreSQL container, not H2 or a local PostgreSQL")
    void usesPostgresContainer() throws Exception {
        String databaseUrl;
        try (Connection connection = dataSource.getConnection()) {
            databaseUrl = connection.getMetaData().getURL();
        }
        String version = jdbcTemplate.queryForObject("SELECT version()", String.class);
        Integer mappedPort = postgres.getMappedPort(5432);

        System.out.println("LAB12 Testcontainers -> image: " + postgres.getDockerImageName()
                + ", mapped port: " + mappedPort + ", datasource URL: " + databaseUrl);
        System.out.println("LAB12 Testcontainers -> " + version);

        assertTrue(postgres.isRunning());
        assertTrue(databaseUrl.startsWith("jdbc:postgresql://"));
        assertTrue(databaseUrl.contains(":" + mappedPort + "/"));
        assertNotNull(version);
        assertTrue(version.startsWith("PostgreSQL"));
    }

    @Test
    @DisplayName("writes a task to PostgreSQL and reads it back")
    void writeAndReadTask() {
        Task created = taskService.create("Testcontainers task");
        taskService.updateCompleted(created.getId(), true);

        Task loaded = taskRepository.findById(created.getId()).orElseThrow();

        assertNotNull(loaded.getId());
        assertEquals("Testcontainers task", loaded.getTitle());
        assertTrue(loaded.isCompleted());
        assertNotNull(loaded.getCreatedAt());
    }
}