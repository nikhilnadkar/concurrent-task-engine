package com.engine.queue;

import com.engine.model.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.*;

class BlockingTaskQueueTest {

    private TaskSubmission createSubmission(String name) {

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

        return new TaskSubmission(metadata, payload);
    }

    @Test
    void shouldInsertAndRetrieveTask() throws InterruptedException {

        BlockingTaskQueue queue = new BlockingTaskQueue(5);

        TaskSubmission submission = createSubmission("Task-1");

        queue.put(submission);

        TaskSubmission result = queue.take();

        assertThat(result).isEqualTo(submission);
        assertThat(queue.isEmpty()).isTrue();
    }

    @Test
    void shouldMaintainFifoOrdering() throws InterruptedException {

        BlockingTaskQueue queue = new BlockingTaskQueue(5);

        TaskSubmission first = createSubmission("Task-1");
        TaskSubmission second = createSubmission("Task-2");
        TaskSubmission third = createSubmission("Task-3");

        queue.put(first);
        queue.put(second);
        queue.put(third);

        assertThat(queue.take()).isEqualTo(first);
        assertThat(queue.take()).isEqualTo(second);
        assertThat(queue.take()).isEqualTo(third);
    }

    @Test
    void shouldRejectInvalidCapacity() {

        assertThatThrownBy(() ->
                new BlockingTaskQueue(0)
        )
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullSubmission() {

        BlockingTaskQueue queue = new BlockingTaskQueue(5);

        assertThatNullPointerException()
                .isThrownBy(() -> queue.put(null));
    }

    @Test
    void producerShouldWaitWhenQueueIsFull() throws Exception {

        BlockingTaskQueue queue = new BlockingTaskQueue(1);

        TaskSubmission first = createSubmission("Task-1");
        TaskSubmission second = createSubmission("Task-2");

        queue.put(first);

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        try {

            Future<?> producer = executor.submit(() -> {
                try {
                    queue.put(second);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(e);
                }
            });

            // The second insertion should be blocked.
            assertThatThrownBy(() ->
                    producer.get(200, TimeUnit.MILLISECONDS)
            ).isInstanceOf(TimeoutException.class);

            // Remove the first task and free queue capacity.
            assertThat(queue.take()).isEqualTo(first);

            // The producer should now complete.
            producer.get(2, TimeUnit.SECONDS);

            assertThat(queue.take()).isEqualTo(second);

        } finally {

            executor.shutdownNow();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void consumerShouldWaitWhenQueueIsEmpty() throws Exception {

        BlockingTaskQueue queue = new BlockingTaskQueue(1);

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        try {

            Future<TaskSubmission> consumer =
                    executor.submit(() -> queue.take());

            // Consumer should be waiting because queue is empty.
            assertThatThrownBy(() ->
                    consumer.get(200, TimeUnit.MILLISECONDS)
            ).isInstanceOf(TimeoutException.class);

            TaskSubmission submission =
                    createSubmission("Task-1");

            queue.put(submission);

            // Consumer should wake up and retrieve the task.
            assertThat(consumer.get(2, TimeUnit.SECONDS))
                    .isEqualTo(submission);

        } finally {

            executor.shutdownNow();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }

    @Test
    void waitingConsumerShouldRespondToInterruption() throws Exception {

        BlockingTaskQueue queue = new BlockingTaskQueue(1);

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        try {

            Future<TaskSubmission> consumer =
                    executor.submit(() -> queue.take());

            assertThatThrownBy(() ->
                    consumer.get(200, TimeUnit.MILLISECONDS)
            ).isInstanceOf(TimeoutException.class);

            consumer.cancel(true);

            assertThat(consumer.isCancelled()).isTrue();

        } finally {

            executor.shutdownNow();
            executor.awaitTermination(2, TimeUnit.SECONDS);
        }
    }
}