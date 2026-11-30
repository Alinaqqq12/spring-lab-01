# Lab 12 - Testing Spring Applications

## Student Information

- Student: Alina Urkenchibaeva
- Group: 2406-IS
- Laboratory work: 12

## Project Description

REST API for task management with automated unit,
slice, HTTP and integration tests.

## Technologies

- Java 21
- Spring Boot 3.5.8
- Maven
- Spring Data JPA
- H2 Database
- PostgreSQL
- JUnit 5
- Mockito
- MockMvc
- TestRestTemplate
- Testcontainers
- Docker
- JaCoCo

## REST API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/tasks | Get all tasks |
| GET | /api/tasks/{id} | Get task by ID |
| POST | /api/tasks | Create a task |
| PATCH | /api/tasks/{id} | Update completion status |
| DELETE | /api/tasks/{id} | Delete a task |
| GET | /api/tasks/paged | Pagination and sorting |

Pagination example:

GET /api/tasks/paged?page=0&size=2&sort=title&direction=asc

## Running the Application

    .\mvnw.cmd spring-boot:run

## Running Tests

Start Docker Desktop before running integration tests.

All tests:

    .\mvnw.cmd clean test "-Dspring.test.context.cache.maxSize=1"

Unit tests:

    .\mvnw.cmd test "-Dtest=TaskServiceTest,TaskServiceCoverageTest"

Controller slice tests:

    .\mvnw.cmd test "-Dtest=TaskControllerTest"

Repository slice tests:

    .\mvnw.cmd test "-Dtest=TaskRepositoryTest"

HTTP tests:

    .\mvnw.cmd test "-Dtest=TaskHttpTest"

PostgreSQL integration tests:

    .\mvnw.cmd test "-Dtest=TaskPostgresIntegrationTest"

Pagination tests:

    .\mvnw.cmd test "-Dtest=TaskPaginationTest"

## Testing Approach

Unit tests isolate the service layer using Mockito.

WebMvcTest tests the controller layer using MockMvc
without starting a real HTTP server.

DataJpaTest tests repository operations and custom
queries using an isolated database.

TestRestTemplate sends real HTTP requests to a running
Spring Boot application. It is used because RestTestClient
is not available in the selected Spring Framework version.

Testcontainers starts a PostgreSQL container for
integration testing without requiring a locally installed
PostgreSQL server.

## Coverage Results

| Class | Initial Line | Final Line | Initial Branch | Final Branch |
|-------|--------------|------------|----------------|--------------|
| TaskController | 90.91% | 100% | N/A | 100% |
| TaskService | 87.50% | 100% | 50% | 100% |

Additional tests cover previously untested validation
branches, including null, empty and blank task titles.

Generate the JaCoCo report:

    .\mvnw.cmd jacoco:report

Reports:

- reports/initial/index.html
- reports/final/index.html

## Additional Challenge

Implemented pagination and sorting with tests for:

- First and last pages
- Ascending and descending sorting
- Empty pages
- Empty database
- Invalid page number
- Invalid page size
- Invalid sorting field
- Invalid sorting direction
- Service exception mapping

## Conclusion

The task management REST API was implemented and tested
using multiple Spring testing approaches. TaskService
and TaskController achieved 100% line and branch coverage.
