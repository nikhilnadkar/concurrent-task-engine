package com.engine.demo;

public class SynchronizedBlockDemo {

    private int counter = 0;

    public void increment() {

        // Some work outside the critical section

        synchronized (this) {
            counter++;
        }
    }

    public int getCounter() {
        synchronized (this) {
            return counter;
        }
    }

    public static void main(String[] args)
            throws InterruptedException {

        SynchronizedBlockDemo demo =
                new SynchronizedBlockDemo();

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) {
                demo.increment();
            }
        });

        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 100_000; i++) {
                demo.increment();
            }
        });

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("Expected: 200000");
        System.out.println("Actual: " + demo.getCounter());
    }
}