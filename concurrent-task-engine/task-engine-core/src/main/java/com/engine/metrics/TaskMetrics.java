package com.engine.metrics;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class TaskMetrics {
    private final AtomicLong submittedTasks = new AtomicLong(0);
    private final AtomicLong successfulTasks = new AtomicLong(0);
    private final AtomicLong failedTasks = new AtomicLong(0);
    private final AtomicInteger activeWorkers = new AtomicInteger(0);
    private final AtomicInteger maximumActiveWorkers = new AtomicInteger(0);

    //Task submission metrics
    public long incrementSubmittedTasks() {
        return submittedTasks.incrementAndGet();
    }

    // Task execution metrics
    public long incrementSuccessfulTasks() {
        return successfulTasks.incrementAndGet();
    }

    // worker metrics
    public long incrementActiveWorkers() {
        int current = activeWorkers.incrementAndGet();
        updateMaximumActiveWorkers(current);
        return current;
    }

    public long decrementSubmittedTasks() {
        return submittedTasks.decrementAndGet();
    }

    public int decrementActiveWorkers() {
        return activeWorkers.decrementAndGet();
    }

    public long incrementFailedTasks() {
        return failedTasks.incrementAndGet();
    }

    //Getters
    public long getSubmittedTasks() {
        return submittedTasks.get();
    }

    public long getSuccessfulTasks() {
        return successfulTasks.get();
    }

    public long getFailedTasks() {
        return failedTasks.get();
    }

    public int getActiveWorkers() {
        return activeWorkers.get();
    }

    public void printMetrics() {

        System.out.println("\n========== TASK ENGINE METRICS ==========");

        System.out.println(
                "Submitted tasks: " + getSubmittedTasks()
        );

        System.out.println(
                "Successful tasks: " + getSuccessfulTasks()
        );

        System.out.println(
                "Failed tasks: " + getFailedTasks()
        );

        System.out.println(
                "Active workers: " + getActiveWorkers()
        );
        System.out.println(
                "Maximum active workers: " + getMaximumActiveWorkers()
        );

        System.out.println("=========================================\n");
    }

    private void updateMaximumActiveWorkers(int current) {
        int previousMaximum = maximumActiveWorkers.get();
        while (current > previousMaximum) {
            boolean updated = maximumActiveWorkers.compareAndSet(
                    previousMaximum, current
            );
            if (updated) {
                break;
            }
            previousMaximum = maximumActiveWorkers.get();
        }
    }
    public int getMaximumActiveWorkers() {
        return maximumActiveWorkers.get();
    }
}
