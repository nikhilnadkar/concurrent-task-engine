package com.engine.worker;

import com.engine.metrics.TaskMetrics;
import com.engine.model.TaskSubmission;
import com.engine.queue.PriorityBlockingTaskQueue;

import java.util.Objects;

public class TaskWorker implements Runnable {
    private final String workerName;
    private final PriorityBlockingTaskQueue queue;
    private final TaskProcessor taskProcessor;
    private final TaskMetrics metrics;
    public TaskWorker(
            String workerName,
            PriorityBlockingTaskQueue queue,
            TaskProcessor taskProcessor,
            TaskMetrics metrics) {
        this.workerName = Objects.requireNonNull(workerName);
        this.queue = Objects.requireNonNull(queue);
        this.taskProcessor = Objects.requireNonNull(taskProcessor);
        this.metrics = Objects.requireNonNull(metrics);
    }

    @Override
    public void run() {
        metrics.incrementActiveWorkers();

        System.out.println(workerName + " started");

        try {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // Wait until a task becomes available
                    TaskSubmission submission = queue.take();

                    System.out.println(
                            workerName + " picked up task: "
                                    + submission.metadata().name()
                    );

                    // Execute the actual task payload
                    taskProcessor.execute(submission.payload());

                    metrics.incrementSuccessfulTasks();

                    System.out.println(
                            workerName + " completed task: "
                                    + submission.metadata().name()
                    );

                } catch (InterruptedException e) {
                    // Restore interrupt status and exit worker
                    Thread.currentThread().interrupt();

                } catch (Exception e) {
                    metrics.incrementFailedTasks();

                    System.err.println(
                            workerName + " failed to execute task: "
                                    + e.getMessage()
                    );
                }
            }
        } finally {
            // Decrement exactly once, when the worker exits
            metrics.decrementActiveWorkers();

            System.out.println(workerName + " stopped");
        }
    }
}
