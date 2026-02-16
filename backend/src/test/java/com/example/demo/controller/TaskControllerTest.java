package com.example.demo.controller;

import com.example.demo.model.dto.TaskDto;
import com.example.demo.security.JwtProvider;
import com.example.demo.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TaskControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private TaskService taskService;

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private UserDetailsService userDetailsService;

    private String getUrl(String uri) {
        return "http://localhost:" + port + uri;
    }

    private HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("test-token");
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);
        return headers;
    }

    @BeforeEach
    void setUp() {
        when(jwtProvider.validateToken("test-token")).thenReturn(true);
        when(jwtProvider.getUsernameFromToken("test-token")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin"))
                .thenReturn(User.builder().username("admin").password("").roles("ADMIN").build());
    }

    @Test
    void getTasks_ShouldReturnList() {
        TaskDto task = TaskDto.builder().id(1L).title("Test").build();
        when(taskService.getTasks(any(), any(), anyInt(), anyInt())).thenReturn(Arrays.asList(task));
        when(taskService.getTotalTasks(any(), any())).thenReturn(1L);

        HttpEntity<Void> request = new HttpEntity<>(getHeaders());
        ResponseEntity<TaskDto[]> response = restTemplate.exchange(getUrl("/api/v1/tasks"), HttpMethod.GET, request,
                TaskDto[].class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().length);
        assertEquals("Test", response.getBody()[0].getTitle());
    }

    @Test
    void getTaskById_ShouldReturnTask() {
        TaskDto task = TaskDto.builder().id(1L).title("Test").build();
        when(taskService.getTaskById(1L)).thenReturn(task);

        HttpEntity<Void> request = new HttpEntity<>(getHeaders());
        ResponseEntity<TaskDto> response = restTemplate.exchange(getUrl("/api/v1/tasks/1"), HttpMethod.GET, request,
                TaskDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test", response.getBody().getTitle());
    }

    @Test
    void createTask_ShouldReturnCreated() {
        TaskDto task = TaskDto.builder().title("New Task").build();
        TaskDto created = TaskDto.builder().id(1L).title("New Task").build();
        when(taskService.createTask(any(TaskDto.class))).thenReturn(created);

        HttpEntity<TaskDto> request = new HttpEntity<>(task, getHeaders());
        ResponseEntity<TaskDto> response = restTemplate.postForEntity(getUrl("/api/v1/tasks"), request, TaskDto.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
    }

    @Test
    void createTask_InvalidData_ShouldReturnBadRequest() {
        TaskDto invalidTask = TaskDto.builder().title("").build(); // Empty title

        HttpEntity<TaskDto> request = new HttpEntity<>(invalidTask, getHeaders());
        ResponseEntity<String> response = restTemplate.postForEntity(getUrl("/api/v1/tasks"), request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void createTask_NumericTitle_ShouldReturnBadRequest() {
        TaskDto invalidTask = TaskDto.builder().title("12345").build(); // Numeric title

        HttpEntity<TaskDto> request = new HttpEntity<>(invalidTask, getHeaders());
        ResponseEntity<String> response = restTemplate.postForEntity(getUrl("/api/v1/tasks"), request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void updateTask_ShouldReturnUpdated() {
        TaskDto task = TaskDto.builder().title("Updated").build();
        when(taskService.updateTask(eq(1L), any(TaskDto.class))).thenReturn(task);

        HttpEntity<TaskDto> request = new HttpEntity<>(task, getHeaders());
        ResponseEntity<TaskDto> response = restTemplate.exchange(getUrl("/api/v1/tasks/1"), HttpMethod.PUT, request,
                TaskDto.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Updated", response.getBody().getTitle());
    }

    @Test
    void deleteTask_ShouldReturnNoContent() {
        HttpEntity<Void> request = new HttpEntity<>(getHeaders());
        ResponseEntity<Void> response = restTemplate.exchange(getUrl("/api/v1/tasks/1"), HttpMethod.DELETE, request,
                Void.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(taskService).deleteTask(1L);
    }
}
