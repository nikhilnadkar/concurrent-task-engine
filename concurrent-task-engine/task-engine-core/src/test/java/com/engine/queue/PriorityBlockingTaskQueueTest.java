
package com.engine.queue;

import com.engine.model.Task;
import com.engine.model.TaskPriority;
import com.engine.model.TaskSubmission;
import com.engine.model.ReportTask;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.*;

class PriorityBlockingTaskQueueTest {

    private TaskSubmission createSubmission(
            String name,
            TaskPriority priority
    ) {
        Task metadata = Task.create(
                name,
                priority,
                Duration.ofSeconds(30),
                2
        );

        ReportTask payload = new ReportTask(
                name,
                priority,
                "PDF"
        );

        return new TaskSubmission(metadata, payload);
    }

    @Test
    void shouldProcessHighPriorityBeforeLowPriority()
            throws InterruptedException {

        PriorityBlockingTaskQueue queue =
                new PriorityBlockingTaskQueue(10);

        queue.put(createSubmission("Low task", TaskPriority.LOW));
        queue.put(createSubmission("High task", TaskPriority.HIGH));
        queue.put(createSubmission("Medium task", TaskPriority.MEDIUM));

        assertThat(queue.take().metadata().name())
                .isEqualTo("High task");

        assertThat(queue.take().metadata().name())
                .isEqualTo("Medium task");

        assertThat(queue.take().metadata().name())
                .isEqualTo("Low task");
    }

    @Test
    void shouldPreserveInsertionOrderForSamePriority()
            throws InterruptedException {

        PriorityBlockingTaskQueue queue =
                new PriorityBlockingTaskQueue(10);

        queue.put(createSubmission("Task A", TaskPriority.HIGH));
        queue.put(createSubmission("Task B", TaskPriority.HIGH));
        queue.put(createSubmission("Task C", TaskPriority.HIGH));

        assertThat(queue.take().metadata().name())
                .isEqualTo("Task A");

        assertThat(queue.take().metadata().name())
                .isEqualTo("Task B");

        assertThat(queue.take().metadata().name())
                .isEqualTo("Task C");
    }

    @Test
    void shouldRejectInvalidCapacity() {

        assertThatIllegalArgumentException()
                .isThrownBy(
                        () -> new PriorityBlockingTaskQueue(0)
                );
    }

    @Test
    void shouldRejectNullSubmission() {

        PriorityBlockingTaskQueue queue =
                new PriorityBlockingTaskQueue(10);

        assertThatNullPointerException()
                .isThrownBy(() -> queue.put(null));
    }

    @Test
    void shouldReturnCorrectSize() throws InterruptedException {

        PriorityBlockingTaskQueue queue =
                new PriorityBlockingTaskQueue(10);

        queue.put(createSubmission("Task A", TaskPriority.HIGH));
        queue.put(createSubmission("Task B", TaskPriority.LOW));

        assertThat(queue.size()).isEqualTo(2);

        queue.take();

        assertThat(queue.size()).isEqualTo(1);
    }

    @Test
    void shouldBlockProducerWhenQueueIsFull()
            throws Exception {

        PriorityBlockingTaskQueue queue =
                new PriorityBlockingTaskQueue(1);

        queue.put(createSubmission("Task A", TaskPriority.HIGH));

        var executor =
                java.util.concurrent.Executors.newSingleThreadExecutor();

        try {
            var future = executor.submit(() ->
                    {
                        try {
                            queue.put(
                                    createSubmission(
                                            "Task B",
                                            TaskPriority.MEDIUM
                                    )
                            );
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
            );

            assertThatThrownBy(
                    () -> future.get(
                            200,
                            java.util.concurrent.TimeUnit.MILLISECONDS
                    )
            ).isInstanceOf(
                    java.util.concurrent.TimeoutException.class
            );

            queue.take();

            future.get(
                    2,
                    java.util.concurrent.TimeUnit.SECONDS
            );

            assertThat(queue.size()).isEqualTo(1);

        } finally {
            executor.shutdownNow();
        }
    }
}
