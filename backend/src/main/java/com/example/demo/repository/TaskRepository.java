package com.example.demo.repository;

import com.example.demo.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);

    Optional<Task> findById(Long id);

    List<Task> findAll();

    List<Task> findPaged(int page, int size);

    List<Task> findTasks(String title, Boolean completed, int page, int size);

    List<Task> findByTitle(String title, int page, int size);

    long count();

    long count(String title, Boolean completed);

    Task update(Task task);

    void deleteById(Long id);
}
