package com.example.demo.service;

import com.example.demo.model.dto.TaskDto;

import java.util.List;

public interface TaskService {
    TaskDto createTask(TaskDto taskDto);

    TaskDto getTaskById(Long id);

    List<TaskDto> getAllTasks();

    List<TaskDto> getPagedTasks(int page, int size);

    List<TaskDto> getTasks(String title, Boolean completed, int page, int size);

    List<TaskDto> searchTasks(String title, int page, int size);

    long getTotalTasks();

    long getTotalTasks(String title, Boolean completed);

    TaskDto updateTask(Long id, TaskDto taskDto);

    void deleteTask(Long id);
}
