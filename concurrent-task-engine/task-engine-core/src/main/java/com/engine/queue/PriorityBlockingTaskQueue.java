package com.engine.queue;

import com.engine.model.TaskSubmission;

import java.util.Comparator;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class PriorityBlockingTaskQueue {
    private record QueuedTask(long sequence, TaskSubmission submission) {}
    private final PriorityQueue<QueuedTask> queue;
    private final int capacity;

    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();

    // Accessed only while holding lock
    private long nextSequence = 0;
    public PriorityBlockingTaskQueue(int capacity) {
        if(capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be greater than 0");
        }
        this.capacity = capacity;
        Comparator<QueuedTask> comparator =
                Comparator.comparingInt(
                        (QueuedTask task) ->
                                task.submission()
                                        .metadata()
                                        .priority()
                                        .ordinal()
                ).thenComparingLong(QueuedTask::sequence);
        this.queue = new PriorityQueue<>(comparator);
    }
    public void put(TaskSubmission submission) throws InterruptedException {
        Objects.requireNonNull(submission, "Task submission cannot be null");
        lock.lockInterruptibly();
        try {
            while(queue.size() == capacity) {
                notFull.await();
            }
            QueuedTask queuedTask = new QueuedTask(nextSequence++, submission);
            queue.offer(queuedTask);
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }
    public TaskSubmission take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            while(queue.isEmpty()) {
                notEmpty.await();
            }
            QueuedTask queuedTask = queue.poll();
            notFull.signal();
            return queuedTask.submission();
        } finally {
            lock.unlock();
        }
    }
    public int size() {

        lock.lock();

        try {
            return queue.size();
        } finally {
            lock.unlock();
        }
    }

    public boolean isEmpty() {

        lock.lock();

        try {
            return queue.isEmpty();
        } finally {
            lock.unlock();
        }
    }

    public int capacity() {
        return capacity;
    }
}
