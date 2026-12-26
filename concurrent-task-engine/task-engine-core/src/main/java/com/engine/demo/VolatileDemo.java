package com.engine.demo;

public class VolatileDemo {

    private static volatile boolean running = true;

    public static void main(String[] args)
            throws InterruptedException {

        Thread worker = new Thread(() -> {

            System.out.println("Worker started");

            while (running) {
                // Simulate continuous background work
            }

            System.out.println("Worker stopped");
        });

        worker.start();

        Thread.sleep(2000);

        System.out.println("Main thread requesting shutdown");

        running = false;

        worker.join();

        System.out.println("Application completed");
    }
}