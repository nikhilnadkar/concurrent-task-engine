package com.engine.registry;

import com.engine.model.TaskSubmission;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTaskRegistry implements TaskRegistry {
    private final ConcurrentHashMap<UUID, TaskSubmission> tasks =
            new ConcurrentHashMap<>();

    @Override
    public void register(TaskSubmission submission) {
        if(submission == null) {
            throw new IllegalArgumentException("Task submission cannot be null");
        }

        UUID taskId = submission.metadata().id();
        TaskSubmission existing =  tasks.putIfAbsent(taskId, submission);

        if(existing != null) {
            throw new IllegalStateException("Task already registered" + taskId);
        }
    }

    @Override
    public Optional<TaskSubmission> findById(UUID taskId) {
        if(taskId == null) {
            throw new IllegalArgumentException("Task id cannot be null");
        }
        return Optional.ofNullable(tasks.get(taskId));
    }

    @Override
    public boolean remove(UUID taskId) {
        if(taskId == null) {
            throw new IllegalArgumentException("Task id cannot be null");
        }
        return tasks.remove(taskId) != null;
    }

    @Override
    public int size() {
        return tasks.size();
    }
}

/* Why not use containsKey() followed by put()?
Consider this implementation:
        if (!tasks.containsKey(taskId)) {
        tasks.put(taskId, submission);
}


It looks correct, but it has a race condition.

Two threads could both execute containsKey() before either executes put().

Both see that the key doesn't exist, and both proceed.

This is a classic check-then-act race condition.

putIfAbsent() solves this with one atomic map operation.

 */
