package com.engine.demo;

import com.engine.model.*;
import com.engine.registry.InMemoryTaskRegistry;

import java.math.BigDecimal;
import java.time.Duration;

public class TaskRegistryDemo {
    public static void main(String[] args) {
        InMemoryTaskRegistry registry = new InMemoryTaskRegistry();

        //Create task metadata
        Task metadata = Task.create(
                "Payment Processing",
                TaskPriority.HIGH,
                Duration.ofSeconds(30),
                3
        );

        //Create task payload
        ExecutableTask payload = new PaymentTask(
                "Payment Processing",
                TaskPriority.HIGH,
                "TXN-1001",
                new BigDecimal("250.00")
        );

        //Combine metadata and payload
        TaskSubmission submission = new TaskSubmission(metadata, payload);

        //Register
        registry.register(submission);
        System.out.println("Registered task: "+ metadata.id());

        //Retrieve
        registry.findById(metadata.id())
                .ifPresent(found -> System.out.println("Found task: "
                        + found.metadata().name()));
        System.out.println(
                "Registry size: " + registry.size()
        );

        //Remove
        boolean removed = registry.remove(metadata.id());
        System.out.println("Removed: "+ removed);
        System.out.println(
                "Registry size after removal: " +
                        registry.size()
        );
    }
}
