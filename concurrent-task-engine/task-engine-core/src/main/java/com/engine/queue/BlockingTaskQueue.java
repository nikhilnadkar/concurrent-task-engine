package com.engine.queue;

import com.engine.model.TaskSubmission;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BlockingTaskQueue {
    private final Deque<TaskSubmission> queue;
    private final int capacity;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    public BlockingTaskQueue(int capacity) {
        if(capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be greater than zero");
        }
        this.capacity = capacity;
        this.queue = new ArrayDeque<>(capacity);
    }

    public void put(TaskSubmission submission) throws InterruptedException {
        Objects.requireNonNull(submission,
                "Task submission cannot be null");
        lock.lockInterruptibly();

        try {
            // Wait while the queue is full.
            while(queue.size() == capacity) {
                notFull.await();
            }
            queue.addLast(submission);
            // Notify a waiting consumer.
            notEmpty.signal();
        }
        finally {
            lock.unlock();
        }
    }
    public TaskSubmission take() throws InterruptedException {
        lock.lockInterruptibly();
        try {
            // Wait while the queue is empty.
            while(queue.isEmpty()) {
                notEmpty.await();
            }
            TaskSubmission submission = queue.removeFirst();
            // Notify a waiting producer.
            notFull.signal();
            return submission;
        }
        finally {
            lock.unlock();
        }
    }
    public int size() {
        lock.lock();
        try {
            return queue.size();
        }
        finally{
            lock.unlock();
        }
    }
    public boolean isEmpty() {
        lock.lock();
        try {
            return queue.isEmpty();
        }
        finally{
            lock.unlock();
        }
    }
    public int capacity() {
        return capacity;
    }
}
