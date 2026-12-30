
package com.engine.metrics;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

class TaskCounterTest {

    @Test
    void shouldCountConcurrentIncrementsCorrectly()
            throws InterruptedException {

        TaskCounter counter = new TaskCounter();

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

                            counter.incrementSubmitted();
                        }
                    } finally {
                        finished.countDown();
                    }
                });
            }

            finished.await();

            assertThat(counter.getSubmittedCount())
                    .isEqualTo(100_000);

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldResetCounter() {

        TaskCounter counter = new TaskCounter();

        counter.incrementSubmitted();
        counter.incrementSubmitted();

        assertThat(counter.reset()).isEqualTo(2);
        assertThat(counter.getSubmittedCount()).isZero();
    }
}
