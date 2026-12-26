
package com.engine.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskTest {

    @Test
    void shouldCreateValidTask() {

        Task task = Task.create(
                "Generate Monthly Report",
                TaskPriority.HIGH,
                Duration.ofSeconds(30),
                3
        );

        assertThat(task.id()).isNotNull();
        assertThat(task.name())
                .isEqualTo("Generate Monthly Report");

        assertThat(task.priority())
                .isEqualTo(TaskPriority.HIGH);

        assertThat(task.timeout())
                .isEqualTo(Duration.ofSeconds(30));

        assertThat(task.maxRetries()).isEqualTo(3);
    }

    @Test
    void shouldRejectNullTaskId() {

        assertThatThrownBy(() ->
                new Task(
                        null,
                        "Generate Report",
                        TaskPriority.HIGH,
                        Duration.ofSeconds(30),
                        3
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Task ID cannot be null");
    }

    @Test
    void shouldRejectEmptyTaskName() {

        assertThatThrownBy(() ->
                Task.create(
                        " ",
                        TaskPriority.HIGH,
                        Duration.ofSeconds(30),
                        3
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Task name cannot be empty");
    }

    @Test
    void shouldRejectNullPriority() {

        assertThatThrownBy(() ->
                Task.create(
                        "Generate Report",
                        null,
                        Duration.ofSeconds(30),
                        3
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Task priority cannot be null");
    }

    @Test
    void shouldRejectInvalidTimeout() {

        assertThatThrownBy(() ->
                Task.create(
                        "Generate Report",
                        TaskPriority.HIGH,
                        Duration.ZERO,
                        3
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Task timeout must be positive");
    }

    @Test
    void shouldRejectNegativeRetries() {

        assertThatThrownBy(() ->
                Task.create(
                        "Generate Report",
                        TaskPriority.HIGH,
                        Duration.ofSeconds(30),
                        -1
                )
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Maximum retries cannot be negative");
    }

    @Test
    void shouldGenerateUniqueTaskIds() {

        Task first = Task.create(
                "Task One",
                TaskPriority.HIGH,
                Duration.ofSeconds(30),
                3
        );

        Task second = Task.create(
                "Task Two",
                TaskPriority.LOW,
                Duration.ofSeconds(30),
                1
        );

        assertThat(first.id()).isNotEqualTo(second.id());
    }

    @Test
    void shouldSupportValueBasedEquality() {

        UUID id = UUID.randomUUID();

        Task first = new Task(
                id,
                "Generate Report",
                TaskPriority.HIGH,
                Duration.ofSeconds(30),
                3
        );

        Task second = new Task(
                id,
                "Generate Report",
                TaskPriority.HIGH,
                Duration.ofSeconds(30),
                3
        );

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode())
                .isEqualTo(second.hashCode());
    }

    @Test
    void shouldGenerateDifferentIdsForDifferentTasks() {

        Task first = Task.create(
                "Task A",
                TaskPriority.HIGH,
                Duration.ofSeconds(10),
                3
        );

        Task second = Task.create(
                "Task B",
                TaskPriority.HIGH,
                Duration.ofSeconds(10),
                3
        );

        assertThat(first.id()).isNotEqualTo(second.id());
    }
}
