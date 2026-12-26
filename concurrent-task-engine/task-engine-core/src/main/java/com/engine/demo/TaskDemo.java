
package com.engine.demo;

import com.engine.model.Task;
import com.engine.model.TaskPriority;

import java.time.Duration;
import java.util.List;

public class TaskDemo {

    public static void main(String[] args) {

        Task task1 = Task.create(
                "Process Payment",
                TaskPriority.HIGH,
                Duration.ofSeconds(10),
                3
        );

        Task task2 = Task.create(
                "Generate Report",
                TaskPriority.MEDIUM,
                Duration.ofMinutes(2),
                2
        );

        Task task3 = Task.create(
                "Send Notification",
                TaskPriority.LOW,
                Duration.ofSeconds(20),
                1
        );

        List<Task> tasks = List.of(
                task1,
                task2,
                task3
        );

        for (Task task : tasks) {

            System.out.println("Task ID: " + task.id());
            System.out.println("Task Name: " + task.name());
            System.out.println("Priority: " + task.priority());
            System.out.println("Timeout: " + task.timeout());
            System.out.println("Retries: " + task.maxRetries());

            System.out.println("--------------------------");
        }
    }
}
