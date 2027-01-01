
package com.engine.metrics;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

class TaskMetricsTest {

    @Test
    void shouldTrackTaskCounters() {

        TaskMetrics metrics = new TaskMetrics();

        metrics.incrementSubmittedTasks();
        metrics.incrementSubmittedTasks();

        metrics.incrementSuccessfulTasks();
        metrics.incrementFailedTasks();

        assertThat(metrics.getSubmittedTasks()).isEqualTo(2);
        assertThat(metrics.getSuccessfulTasks()).isEqualTo(1);
        assertThat(metrics.getFailedTasks()).isEqualTo(1);
    }

    @Test
    void shouldTrackActiveWorkers() {

        TaskMetrics metrics = new TaskMetrics();

        metrics.incrementActiveWorkers();
        metrics.incrementActiveWorkers();
        metrics.incrementActiveWorkers();

        assertThat(metrics.getActiveWorkers()).isEqualTo(3);

        metrics.decrementActiveWorkers();

        assertThat(metrics.getActiveWorkers()).isEqualTo(2);
        assertThat(metrics.getMaximumActiveWorkers()).isEqualTo(3);
    }

    @Test
    void shouldCountConcurrentIncrementsCorrectly()
            throws InterruptedException {

        TaskMetrics metrics = new TaskMetrics();

        int numberOfThreads = 10;
        int incrementsPerThread = 10_000;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfThreads);

        CountDownLatch finished =
                new CountDownLatch(numberOfThreads);

        try {

            for (int i = 0; i < numberOfThreads; i++) {

                executor.submit(() -> {

                    try {
                        for (int j = 0;
                             j < incrementsPerThread;
                             j++) {

                            metrics.incrementSubmittedTasks();
                        }

                    } finally {
                        finished.countDown();
                    }
                });
            }

            finished.await();

            assertThat(metrics.getSubmittedTasks())
                    .isEqualTo(100_000);

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldRollbackInterruptedSubmissionCount() {

        TaskMetrics metrics = new TaskMetrics();

        metrics.incrementSubmittedTasks();
        metrics.decrementSubmittedTasks();

        assertThat(metrics.getSubmittedTasks()).isZero();
    }
}
