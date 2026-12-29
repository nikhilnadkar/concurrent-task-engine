package com.engine.model;

import java.util.Objects;

public record TaskSubmission(Task metadata,
                             ExecutableTask payload) {

    public TaskSubmission {
        Objects.requireNonNull(metadata, "Task metadata cannot be null");
        Objects.requireNonNull(payload, "Task payload cannot be null");

        if(!metadata.name().equals(payload.taskName())) {
            throw new IllegalArgumentException(
                    "Task metadata must match payload task name"
            );
        }
        if (metadata.priority() != payload.priority()) {
            throw new IllegalArgumentException(
                    "Task metadata priority must match payload priority"
            );
        }
    }
}
