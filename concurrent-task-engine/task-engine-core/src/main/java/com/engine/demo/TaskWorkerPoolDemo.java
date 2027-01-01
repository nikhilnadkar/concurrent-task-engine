package com.engine.demo;

import com.engine.executor.TaskWorkerPool;
import com.engine.model.EmailTask;
import com.engine.model.PaymentTask;
import com.engine.model.ReportTask;
import com.engine.model.Task;
import com.engine.model.TaskPriority;
import com.engine.model.TaskSubmission;
import com.engine.queue.PriorityBlockingTaskQueue;
import com.engine.worker.DefaultTaskProcessor;

import java.math.BigDecimal;
import java.time.Duration;

public class TaskWorkerPoolDemo {

    public static void main(String[] args)
            throws InterruptedException {

        PriorityBlockingTaskQueue queue =
                new PriorityBlockingTaskQueue(10);

        DefaultTaskProcessor processor =
                new DefaultTaskProcessor();

        TaskWorkerPool pool =
                new TaskWorkerPool(3, queue, processor);

        pool.start();

        pool.submit(createReportTask(
                "Monthly report",
                TaskPriority.LOW
        ));

        pool.submit(createEmailTask(
                "Customer notification",
                TaskPriority.MEDIUM
        ));

        pool.submit(createPaymentTask(
                "Payment-1001",
                TaskPriority.HIGH
        ));

        pool.submit(createReportTask(
                "Annual report",
                TaskPriority.LOW
        ));

        pool.submit(createPaymentTask(
                "Payment-1002",
                TaskPriority.HIGH
        ));

        pool.submit(createEmailTask(
                "Welcome email",
                TaskPriority.MEDIUM
        ));

        // Allow demo tasks to finish.
        Thread.sleep(6000);

        pool.getMetrics().printMetrics();

        pool.shutdown();
    }

    private static TaskSubmission createReportTask(
            String name,
            TaskPriority priority
    ) {
        Task metadata = Task.create(
                name, priority, Duration.ofSeconds(30), 2
        );

        ReportTask payload = new ReportTask(
                name, priority, "PDF"
        );

        return new TaskSubmission(metadata, payload);
    }

    private static TaskSubmission createEmailTask(
            String name,
            TaskPriority priority
    ) {
        Task metadata = Task.create(
                name, priority, Duration.ofSeconds(30), 2
        );

        EmailTask payload = new EmailTask(
                name, priority, "customer@example.com", "Notification"
        );

        return new TaskSubmission(metadata, payload);
    }

    private static TaskSubmission createPaymentTask(
            String name,
            TaskPriority priority
    ) {
        Task metadata = Task.create(
                name, priority, Duration.ofSeconds(30), 2
        );

        PaymentTask payload = new PaymentTask(
                name,
                priority,
                name,
                new BigDecimal("100.00")
        );

        return new TaskSubmission(metadata, payload);
    }
}