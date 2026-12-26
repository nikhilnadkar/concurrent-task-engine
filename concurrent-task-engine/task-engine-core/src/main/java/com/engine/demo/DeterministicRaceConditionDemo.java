package com.engine.demo;

import java.util.concurrent.CountDownLatch;

public class DeterministicRaceConditionDemo {
    private static int counter = 0;

    public static void main(String[] args) throws InterruptedException {

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        Runnable task = () -> {
            int currentValue = counter;

            // Tell main thread that this thread has read the value.
            ready.countDown();

            try {
                start.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            counter =  currentValue + 1;
        };
        Thread thread1 = new Thread(task);
        Thread thread2 = new Thread(task);

        thread1.start();
        thread2.start();

        // Wait until both threads have read counter.
        ready.await();

        // Allow both threads to continue.
        start.countDown();

        thread1.join();
        thread2.join();

        System.out.println("Expected: 2");
        System.out.println("Actual: " + counter);
    }
}
