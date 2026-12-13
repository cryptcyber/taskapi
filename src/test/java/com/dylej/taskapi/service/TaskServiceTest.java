package com.dylej.taskapi.service;

import com.dylej.taskapi.entity.Task;
import com.dylej.taskapi.exception.ResourceNotFoundException;
import com.dylej.taskapi.mapper.TaskMapper;
import com.dylej.taskapi.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;

    @Test
    void deleteRemovesTaskWhenItExists() {
        Task task = Task.builder().id(1L).build();
        when(taskRepository.findByIdAndOwner_Username(1L, "owner"))
                .thenReturn(Optional.of(task));

        taskService.deleteForOwner(1L, "owner");

        verify(taskRepository).delete(task);
    }

    @Test
    void deleteThrowsWhenTaskDoesNotExist() {
        when(taskRepository.findByIdAndOwner_Username(1L, "owner"))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> taskService.deleteForOwner(1L, "owner"));

        verify(taskRepository, never()).delete(org.mockito.ArgumentMatchers.any(Task.class));
    }
}
