package com.example.demo.service.impl;

import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Task;
import com.example.demo.model.dto.TaskDto;
import com.example.demo.repository.TaskRepository;
import com.example.demo.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final com.example.demo.model.mapper.TaskMapper taskMapper;

    @Override
    @Transactional
    public TaskDto createTask(TaskDto taskDto) {
        Task task = taskMapper.toEntity(taskDto);
        task.setCreatedAt(LocalDateTime.now());

        Task savedTask = taskRepository.save(task);
        return taskMapper.toDto(savedTask);
    }

    @Override
    public TaskDto getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.toDto(task);
    }

    @Override
    public List<TaskDto> getTasks(String title, Boolean completed, int page, int size) {
        return taskRepository.findTasks(title, completed, page, size).stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public long getTotalTasks(String title, Boolean completed) {
        return taskRepository.count(title, completed);
    }

    @Override
    public List<TaskDto> getAllTasks() {
        return getTasks(null, null, 0, 1000); // For backward compatibility
    }

    // Deprecated methods for backward compatibility
    @Override
    public List<TaskDto> getPagedTasks(int page, int size) {
        return getTasks(null, null, page, size);
    }

    @Override
    public List<TaskDto> searchTasks(String title, int page, int size) {
        return getTasks(title, null, page, size);
    }

    @Override
    public long getTotalTasks() {
        return getTotalTasks(null, null);
    }

    @Override
    @Transactional
    public TaskDto updateTask(Long id, TaskDto taskDto) {
        Task existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        taskMapper.updateEntityFromDto(taskDto, existingTask);
        existingTask.setUpdatedAt(LocalDateTime.now());

        Task updatedTask = taskRepository.update(existingTask);
        return taskMapper.toDto(updatedTask);
    }

    @Override
    @Transactional
    public void deleteTask(Long id) {
        if (taskRepository.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

}
