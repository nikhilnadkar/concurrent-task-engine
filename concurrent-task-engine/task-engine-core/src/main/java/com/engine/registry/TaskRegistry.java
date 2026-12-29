package com.engine.registry;

import com.engine.model.TaskSubmission;

import java.util.Optional;
import java.util.UUID;

public interface TaskRegistry {
    void register(TaskSubmission submission);
    Optional<TaskSubmission> findById(UUID taskId);
    boolean remove(UUID taskId);
    int size();
}
