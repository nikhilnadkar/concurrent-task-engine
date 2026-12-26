package com.engine.demo;

public class UnsafeCounterDemo {
    private static int counter = 0;

    public static void main(String[] args) throws InterruptedException {
        int numberOfThreads = 10;
        int incrementsPerThread = 100_000;

        Thread[] threads = new Thread[numberOfThreads];

        for (int i = 0; i < numberOfThreads; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < incrementsPerThread; j++) {
                    counter++;
                }
            });
            threads[i].start();
        }
        for(Thread thread : threads){
            thread.join();
        }
        int expected = numberOfThreads * incrementsPerThread;

        System.out.println("Expected: "+ expected);
        System.out.println("Actual: "+ counter);
    }
}
