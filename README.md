\# LAB12 — Testing Spring Applications



Student: Sembai Aida, group IT1-2406-IS (marker: LAB12 Sembai Aida IT1-2406-IS)

Project: spring-lab-01, branch lab12. Lab 12 code is in package kz.iitu.springlab.task

(Task entity, TaskRepository, TaskService, TaskController, REST API /api/tasks).



\## Requirements

\- Java 17+ (checked with Java 25), Maven Wrapper is included (mvnw / mvnw.cmd)

\- Spring Boot 3.5.16 (Spring Framework 6.2.19)

\- Docker Desktop must be running ONLY for the Testcontainers integration test



Commands below are for Windows PowerShell (.\\mvnw.cmd). On Linux/macOS use ./mvnw.



\## Run all tests and build the coverage report

&#x20;   .\\mvnw.cmd clean test

&#x20;   .\\mvnw.cmd jacoco:report

HTML report: target/site/jacoco/index.html



\## Unit tests (JUnit 5 + Mockito, no Spring context)

&#x20;   .\\mvnw.cmd test -Dtest=TaskServiceTest



\## Slice tests (only part of the Spring context)

&#x20;   .\\mvnw.cmd test -Dtest=TaskControllerTest

@WebMvcTest + MockMvc, TaskService is mocked with @MockitoBean.



&#x20;   .\\mvnw.cmd test -Dtest=TaskRepositoryTest

@DataJpaTest, embedded H2 database, rollback after each test.



\## HTTP test on a running server

&#x20;   .\\mvnw.cmd test -Dtest=TaskHttpTest

@SpringBootTest(webEnvironment = RANDOM\_PORT) + TestRestTemplate.

RestTestClient requires Spring Framework 7.0 (Spring Boot 4); this project uses

Spring Framework 6.2.19, so TestRestTemplate is used instead.



\## Integration test with Testcontainers (Docker required)

&#x20;   .\\mvnw.cmd test -Dtest=TaskPostgresIntegrationTest

Starts postgres:16-alpine in a disposable Docker container; @ServiceConnection

connects Spring to it, so no locally installed PostgreSQL is needed.



\## Notes

\- Mockito is loaded as a -javaagent (maven-surefire-plugin argLine), because

&#x20; the default self-attach of the inline mock maker fails on Java 25.

\- JaCoCo 0.8.14 writes coverage data to C:/Users/Public/jacoco-lab12/jacoco.exec

&#x20; (ASCII-only path: the JaCoCo agent fails with a Cyrillic user folder in the path).

