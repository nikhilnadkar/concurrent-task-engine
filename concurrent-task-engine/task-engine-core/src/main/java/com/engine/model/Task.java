package com.engine.model;

import java.time.Duration;
import java.util.UUID;

public record Task(UUID id,
                   String name,
                   TaskPriority priority,
                   Duration timeout,
                   int maxRetries) {

    public Task {
        if(id == null) {
            throw new IllegalArgumentException("Task ID cannot be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Task name cannot be empty"
            );
        }

        if (priority == null) {
            throw new IllegalArgumentException(
                    "Task priority cannot be null"
            );
        }

        if (timeout == null ||
                timeout.isZero() ||
                timeout.isNegative()) {

            throw new IllegalArgumentException(
                    "Task timeout must be positive"
            );
        }

        if (maxRetries < 0) {
            throw new IllegalArgumentException(
                    "Maximum retries cannot be negative"
            );
        }

        if (name.length() > 100) {
            throw new IllegalArgumentException(
                    "Task name cannot exceed 100 characters"
            );
        }
    }
    public static Task create(String name, TaskPriority priority,Duration timeout,
                              int maxRetries) {
        return new Task(UUID.randomUUID(), name, priority, timeout, maxRetries);
    }

}
