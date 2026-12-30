package com.engine.metrics;

import java.util.concurrent.atomic.AtomicInteger;

public class TaskCounter {
    private final AtomicInteger submittedTasks = new AtomicInteger(0);

    public int incrementSubmitted() {
        return submittedTasks.incrementAndGet();
    }
    public int getSubmittedCount() {
        return submittedTasks.get();
    }
    public int reset() {
        return submittedTasks.getAndSet(0);
    }
}
