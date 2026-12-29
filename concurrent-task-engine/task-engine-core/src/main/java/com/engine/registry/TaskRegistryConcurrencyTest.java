package com.engine.registry;

import com.engine.model.*;

import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class TaskRegistryConcurrencyTest {

    @Test
    void shouldRegisterTasksConcurrently() throws Exception {

        InMemoryTaskRegistry registry =
                new InMemoryTaskRegistry();

        int numberOfThreads = 10;
        int tasksPerThread = 1_000;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfThreads);

        CountDownLatch start =
                new CountDownLatch(1);

        CountDownLatch finished =
                new CountDownLatch(numberOfThreads);

        try {

            for (int i = 0; i < numberOfThreads; i++) {

                executor.submit(() -> {

                    try {

                        start.await();

                        for (int j = 0; j < tasksPerThread; j++) {

                            String name = UUID.randomUUID().toString();

                            Task metadata = Task.create(
                                    name,
                                    TaskPriority.MEDIUM,
                                    Duration.ofSeconds(30),
                                    2
                            );

                            ExecutableTask payload = new PaymentTask(
                                    name,
                                    TaskPriority.MEDIUM,
                                    UUID.randomUUID().toString(),
                                    new BigDecimal("100.00")
                            );

                            registry.register(
                                    new TaskSubmission(metadata, payload)
                            );
                        }

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                    } finally {

                        finished.countDown();
                    }
                });
            }

            // Release all worker threads together.
            start.countDown();

            boolean completed = finished.await(
                    30,
                    TimeUnit.SECONDS
            );

            assertThat(completed).isTrue();

            assertThat(registry.size()).isEqualTo(10_000);

        } finally {

            executor.shutdownNow();

            executor.awaitTermination(
                    5,
                    TimeUnit.SECONDS
            );
        }
    }
}