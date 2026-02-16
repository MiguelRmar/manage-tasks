package com.example.demo.model.mapper;

import com.example.demo.model.Task;
import com.example.demo.model.dto.TaskDto;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskDto toDto(Task task) {
        if (task == null) {
            return null;
        }
        return TaskDto.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .completed(task.isCompleted())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }

    public Task toEntity(TaskDto taskDto) {
        if (taskDto == null) {
            return null;
        }
        return Task.builder()
                .id(taskDto.getId())
                .title(taskDto.getTitle())
                .description(taskDto.getDescription())
                .completed(taskDto.isCompleted())
                .createdAt(taskDto.getCreatedAt())
                .updatedAt(taskDto.getUpdatedAt())
                .build();
    }

    public void updateEntityFromDto(TaskDto dto, Task entity) {
        if (dto == null || entity == null) {
            return;
        }
        if (dto.getId() != null)
            entity.setId(dto.getId()); // Usually distinct update logic
        // But for updateTask, we usually copy all fields except IDs/Audit
        if (dto.getTitle() != null)
            entity.setTitle(dto.getTitle());
        if (dto.getDescription() != null)
            entity.setDescription(dto.getDescription());
        entity.setCompleted(dto.isCompleted());
        // createdAt/updatedAt handled by DB or listener
    }
}
