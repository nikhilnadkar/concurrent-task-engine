package com.engine.model;

public record EmailTask(String taskName,
                        TaskPriority priority,
                        String recipient,
                        String subject) implements ExecutableTask {
}
