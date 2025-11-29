package com.example.todo;

import com.example.todo.domain.Priority;
import com.example.todo.dto.TodoRequest;
import com.example.todo.dto.TodoResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TodoControllerIntegrationTest {
    @Autowired
    private TestRestTemplate rest;

    @Test
    void createAndGet() {
        TodoRequest req = new TodoRequest();
        req.setTitle("Write tests");
        req.setDescription("Add integration test");
        req.setDueDate(LocalDate.now().plusDays(1));
        req.setPriority(Priority.HIGH);

        ResponseEntity<TodoResponse> created = rest.postForEntity("/api/todos", req, TodoResponse.class);
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        assertNotNull(created.getBody());
        Long id = created.getBody().getId();

        ResponseEntity<TodoResponse> fetched = rest.getForEntity("/api/todos/" + id, TodoResponse.class);
        assertEquals(HttpStatus.OK, fetched.getStatusCode());
        assertNotNull(fetched.getBody());
        assertEquals("Write tests", fetched.getBody().getTitle());
        assertEquals(Priority.HIGH, fetched.getBody().getPriority());
    }

    @Test
    void updateAndDelete() {
        TodoRequest req = new TodoRequest();
        req.setTitle("Task");
        ResponseEntity<TodoResponse> created = rest.postForEntity("/api/todos", req, TodoResponse.class);
        Long id = created.getBody().getId();

        TodoRequest update = new TodoRequest();
        update.setCompleted(true);
        ResponseEntity<TodoResponse> updated = rest.exchange("/api/todos/" + id, HttpMethod.PUT, new HttpEntity<>(update), TodoResponse.class);
        assertEquals(HttpStatus.OK, updated.getStatusCode());
        assertTrue(updated.getBody().isCompleted());

        ResponseEntity<Void> deleted = rest.exchange("/api/todos/" + id, HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);
        assertEquals(HttpStatus.NO_CONTENT, deleted.getStatusCode());

        ResponseEntity<TodoResponse> missing = rest.getForEntity("/api/todos/" + id, TodoResponse.class);
        assertEquals(HttpStatus.NOT_FOUND, missing.getStatusCode());
    }
}
