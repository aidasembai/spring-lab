// LAB12 Sembai Aida IT1-2406-IS | Task 7: HTTP-level test on a running server
package kz.iitu.springlab.task;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.SpringVersion;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

/*
 * Version limitation (Task 7):
 * RestTestClient was added in Spring Framework 7.0 (Spring Boot 4.x).
 * This project uses Spring Boot 3.5.16 with Spring Framework 6.2.x, so RestTestClient is not available.
 * The same HTTP checks are done with TestRestTemplate, which is supported by Spring Boot 3.x.
 * This is NOT a mock MVC test: webEnvironment = RANDOM_PORT starts a real embedded Tomcat server
 * and TestRestTemplate sends real HTTP requests to it.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("LAB12 Sembai Aida IT1-2406-IS | Task API HTTP tests on a running server")
class TaskHttpTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Version check: Spring Framework 6.x has no RestTestClient (added in 7.0)")
    void projectVersionHasNoRestTestClient() {
        String framework = SpringVersion.getVersion();
        System.out.println("LAB12 versions -> Spring Boot: " + SpringBootVersion.getVersion()
                + ", Spring Framework: " + framework + ", server port: " + port);
        assertTrue(framework.startsWith("6."), "Expected Spring Framework 6.x, got " + framework);
    }

    @Test
    @DisplayName("POST /api/tasks over HTTP returns 201 and the created task")
    void createTaskOverHttp() {
        ResponseEntity<TaskResponse> response = restTemplate.postForEntity(
                "/api/tasks", new CreateTaskRequest("HTTP create test"), TaskResponse.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getHeaders().getLocation());
        TaskResponse body = response.getBody();
        assertNotNull(body);
        assertNotNull(body.id());
        assertEquals("HTTP create test", body.title());
        assertFalse(body.completed());
    }

    @Test
    @DisplayName("GET /api/tasks/{id} over HTTP returns 200 and the task")
    void readTaskOverHttp() {
        TaskResponse created = restTemplate.postForEntity(
                "/api/tasks", new CreateTaskRequest("HTTP read test"), TaskResponse.class).getBody();
        assertNotNull(created);

        ResponseEntity<TaskResponse> response = restTemplate.getForEntity(
                "/api/tasks/{id}", TaskResponse.class, created.id());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        TaskResponse body = response.getBody();
        assertNotNull(body);
        assertEquals(created.id(), body.id());
        assertEquals("HTTP read test", body.title());
    }

    @Test
    @DisplayName("GET /api/tasks/{id} over HTTP returns 404 for a missing task")
    void readMissingTaskOverHttp() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/tasks/{id}", String.class, 999999);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("Task with id 999999 not found"));
    }
}