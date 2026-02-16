package com.example.demo.model.mapper;

import com.example.demo.model.dto.TaskDto;
import com.example.demo.model.Task;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class TaskMapperTest {

    private final TaskMapper mapper = new TaskMapper();

    @Test
    void shouldMapEntityToDto() {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Test Task");
        task.setDescription("Description");
        task.setCompleted(true);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        TaskDto dto = mapper.toDto(task);

        assertNotNull(dto);
        assertEquals(task.getId(), dto.getId());
        assertEquals(task.getTitle(), dto.getTitle());
        assertEquals(task.getDescription(), dto.getDescription());
        assertEquals(task.isCompleted(), dto.isCompleted());
        assertEquals(task.getCreatedAt(), dto.getCreatedAt());
        assertEquals(task.getUpdatedAt(), dto.getUpdatedAt());
    }

    @Test
    void shouldMapDtoToEntity() {
        TaskDto dto = TaskDto.builder()
                .id(1L)
                .title("Test Task")
                .description("Description")
                .completed(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Task task = mapper.toEntity(dto);

        assertNotNull(task);
        assertEquals(dto.getId(), task.getId());
        assertEquals(dto.getTitle(), task.getTitle());
        assertEquals(dto.getDescription(), task.getDescription());
        assertEquals(dto.isCompleted(), task.isCompleted());
        assertEquals(dto.getCreatedAt(), task.getCreatedAt());
        assertEquals(dto.getUpdatedAt(), task.getUpdatedAt());
    }

    @Test
    void shouldHandleNulls() {
        assertNull(mapper.toDto(null));
        assertNull(mapper.toEntity(null));
    }
}
