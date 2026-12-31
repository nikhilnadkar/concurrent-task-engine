package com.engine.worker;

import com.engine.model.TaskSubmission;
import com.engine.queue.PriorityBlockingTaskQueue;

import java.util.Objects;

public class TaskWorker implements Runnable {
    private final String workerName;
    private final PriorityBlockingTaskQueue queue;
    private final TaskProcessor taskProcessor;
    public TaskWorker(
            String workerName,
            PriorityBlockingTaskQueue queue,
            TaskProcessor taskProcessor) {
        this.workerName = Objects.requireNonNull(workerName);
        this.queue = Objects.requireNonNull(queue);
        this.taskProcessor = Objects.requireNonNull(taskProcessor);
    }

    @Override
    public void run() {
        System.out.println(workerName + " started");
        while(!Thread.currentThread().isInterrupted()) {
            try {
                // Wait until a task becomes available
                TaskSubmission submission = queue.take();
                System.out.println(
                        workerName + " picked up task: "
                                + submission.metadata().name()
                );

                // Execute the actual task payload
                taskProcessor.execute(submission.payload());
                System.out.println(
                        workerName + " completed task: "
                                + submission.metadata().name()
                );
            } catch (InterruptedException e) {
                // Restore interrupt status and exit worker
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                // One task failure should not kill the worker
                System.err.println(
                        workerName + " failed to execute task: "
                                + e.getMessage()
                );
            }
        }
        System.out.println(workerName + " stopped");
    }
}
