package com.engine.demo;

import com.engine.model.*;
import com.engine.queue.BlockingTaskQueue;

import java.time.Duration;

public class BlockingTaskQueueDemo {

    public static void main(String[] args)
            throws InterruptedException {

        BlockingTaskQueue queue =
                new BlockingTaskQueue(2);

        Thread producer = new Thread(() -> {

            try {

                for (int i = 1; i <= 5; i++) {

                    String name = "Task-" + i;

                    Task metadata = Task.create(
                            name,
                            TaskPriority.MEDIUM,
                            Duration.ofSeconds(30),
                            2
                    );

                    ExecutableTask payload = new ReportTask(
                            name,
                            TaskPriority.MEDIUM,
                            "REPORT"
                    );

                    TaskSubmission submission =
                            new TaskSubmission(metadata, payload);

                    System.out.println(
                            "Produced: " + name +
                                    ", queue size: " + queue.size()
                    );

                    queue.put(submission);

                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {

            try {

                for (int i = 1; i <= 5; i++) {

                    TaskSubmission submission = queue.take();

                    System.out.println(
                            "Consumed: " +
                                    submission.metadata().name()
                    );

                    Thread.sleep(1000);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println("Queue size: " + queue.size());
    }
}