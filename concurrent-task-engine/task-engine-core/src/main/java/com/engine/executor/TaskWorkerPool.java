package com.engine.executor;

import com.engine.metrics.TaskMetrics;
import com.engine.model.TaskSubmission;
import com.engine.queue.PriorityBlockingTaskQueue;
import com.engine.worker.TaskProcessor;
import com.engine.worker.TaskWorker;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TaskWorkerPool {
    private final PriorityBlockingTaskQueue queue;
    private final TaskProcessor taskProcessor;
    private final TaskMetrics metrics;
    private final List<Thread> workers = new ArrayList<>();

    private boolean started;
    private boolean shutdown;

    public TaskWorkerPool(
            int workerCount,
            PriorityBlockingTaskQueue queue,
            TaskProcessor taskProcessor
    ) {
        this(
                workerCount,
                queue,
                taskProcessor,
                new TaskMetrics()
        );
    }

    public TaskWorkerPool(int workerCount,
                          PriorityBlockingTaskQueue queue,
                          TaskProcessor taskProcessor,
                          TaskMetrics metrics
                          ) {
        if(workerCount <= 0) {
            throw new IllegalArgumentException("Worker count must be greater than zero");
        }
        this.queue = Objects.requireNonNull(queue);
        this.taskProcessor = Objects.requireNonNull(taskProcessor);
        this.metrics = Objects.requireNonNull(metrics);

        for(int i=1; i<=workerCount; i++) {
            String workerName = "task-worker-" + i;

            TaskWorker worker = new TaskWorker(workerName, queue, taskProcessor,  metrics);
            workers.add(new Thread(worker, workerName));
        }
    }

    public synchronized void start() {
        if(started) {
            throw new IllegalStateException("Worker pool has already started");
        }
        if(shutdown) {
            throw new IllegalStateException("Worker pool has been shutdown");
        }
        started = true;

        for(Thread worker : workers) {
            worker.start();
        }
    }

    public void submit(TaskSubmission submission) throws InterruptedException {

        synchronized (this) {
            if(!started || shutdown) {
                throw new IllegalStateException("Worker pool is not accepting tasks");
            }
        }
        // Count the submission before making it visible
        // to workers, so a fast worker cannot finish first.
        metrics.incrementSubmittedTasks();
        try {
            queue.put(submission);
        } catch (InterruptedException e) {
            // The queue did not accept this submission.
            metrics.decrementSubmittedTasks();
            throw e;
        }

    }

    public synchronized void shutdown() {
        if(shutdown) {
            return;
        }
        shutdown = true;
        for(Thread worker : workers) {
            worker.interrupt();
        }
    }
    public int workerCount() {
        return workers.size();
    }
    public TaskMetrics getMetrics() {
        return metrics;
    }
}
