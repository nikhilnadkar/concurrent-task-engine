package com.engine.registry;

import com.engine.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class InMemoryTaskRegistryTest {

    private InMemoryTaskRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new InMemoryTaskRegistry();
    }

    private TaskSubmission createSubmission(String name) {

        Task metadata = Task.create(
                name,
                TaskPriority.HIGH,
                Duration.ofSeconds(30),
                3
        );

        ExecutableTask payload = new PaymentTask(
                name,
                TaskPriority.HIGH,
                UUID.randomUUID().toString(),
                new BigDecimal("100.00")
        );

        return new TaskSubmission(metadata, payload);
    }

    @Test
    void shouldRegisterTask() {

        TaskSubmission submission =
                createSubmission("Payment Task");

        registry.register(submission);

        assertThat(registry.size()).isEqualTo(1);
    }

    @Test
    void shouldFindTaskById() {

        TaskSubmission submission =
                createSubmission("Payment Task");

        registry.register(submission);

        var result = registry.findById(
                submission.metadata().id()
        );

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(submission);
    }

    @Test
    void shouldReturnEmptyWhenTaskDoesNotExist() {

        var result = registry.findById(UUID.randomUUID());

        assertThat(result).isEmpty();
    }

    @Test
    void shouldRejectDuplicateTaskId() {

        TaskSubmission first =
                createSubmission("First Task");

        TaskSubmission duplicate = new TaskSubmission(
                new Task(
                        first.metadata().id(),
                        "First Task",
                        TaskPriority.HIGH,
                        Duration.ofSeconds(30),
                        3
                ),
                first.payload()
        );

        registry.register(first);

        assertThatThrownBy(() ->
                registry.register(duplicate)
        )
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Task already registered");

        assertThat(registry.size()).isEqualTo(1);
    }

    @Test
    void shouldRemoveTask() {

        TaskSubmission submission =
                createSubmission("Payment Task");

        registry.register(submission);

        boolean removed = registry.remove(
                submission.metadata().id()
        );

        assertThat(removed).isTrue();
        assertThat(registry.size()).isZero();
    }

    @Test
    void shouldReturnFalseWhenRemovingUnknownTask() {

        boolean removed = registry.remove(UUID.randomUUID());

        assertThat(removed).isFalse();
    }

    @Test
    void shouldRejectNullSubmission() {

        assertThatThrownBy(() ->
                registry.register(null)
        )
                .isInstanceOf(IllegalArgumentException.class);
    }
}