package com.engine.executor;

import com.engine.model.ReportTask;
import com.engine.model.Task;
import com.engine.model.TaskPriority;
import com.engine.model.TaskSubmission;
import com.engine.queue.PriorityBlockingTaskQueue;
import com.engine.worker.TaskProcessor;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.*;

class TaskWorkerPoolTest {

    private TaskSubmission createTask(String name) {

        Task metadata = Task.create(
                name,
                TaskPriority.MEDIUM,
                Duration.ofSeconds(30),
                2
        );

        ReportTask payload = new ReportTask(
                name,
                TaskPriority.MEDIUM,
                "PDF"
        );

        return new TaskSubmission(metadata, payload);
    }

    @Test
    void shouldCreateConfiguredNumberOfWorkers() {

        var queue = new PriorityBlockingTaskQueue(10);

        TaskWorkerPool pool = new TaskWorkerPool(
                3,
                queue,
                task -> {}
        );

        assertThat(pool.workerCount()).isEqualTo(3);
    }

    @Test
    void shouldExecuteTasksUsingMultipleWorkers()
            throws InterruptedException {

        int taskCount = 6;

        PriorityBlockingTaskQueue queue =
                new PriorityBlockingTaskQueue(10);

        CountDownLatch completed =
                new CountDownLatch(taskCount);

        AtomicInteger executionCount =
                new AtomicInteger(0);

        TaskProcessor processor = task -> {
            executionCount.incrementAndGet();
            completed.countDown();
        };

        TaskWorkerPool pool = new TaskWorkerPool(
                3,
                queue,
                processor
        );

        try {
            pool.start();

            for (int i = 1; i <= taskCount; i++) {
                pool.submit(createTask("Task-" + i));
            }

            boolean allCompleted =
                    completed.await(5, TimeUnit.SECONDS);

            assertThat(allCompleted).isTrue();
            assertThat(executionCount.get()).isEqualTo(taskCount);

        } finally {
            pool.shutdown();
        }
    }

    @Test
    void shouldRejectStartingPoolTwice() {

        TaskWorkerPool pool = new TaskWorkerPool(
                2,
                new PriorityBlockingTaskQueue(10),
                task -> {}
        );

        try {
            pool.start();

            assertThatIllegalStateException()
                    .isThrownBy(pool::start);

        } finally {
            pool.shutdown();
        }
    }

    @Test
    void shouldRejectZeroWorkers() {

        assertThatIllegalArgumentException()
                .isThrownBy(() ->
                        new TaskWorkerPool(
                                0,
                                new PriorityBlockingTaskQueue(10),
                                task -> {}
                        )
                );
    }
}