package com.dylej.taskapi.repository;

import com.dylej.taskapi.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskRepository
        extends JpaRepository<Task, Long> {

    List<Task> findAllByOwner_Username(String username);

    Optional<Task> findByIdAndOwner_Username(Long id, String username);
}