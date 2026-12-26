package com.engine.demo;

public class ThreadDemo {
    public static void main(String[] args) throws InterruptedException {
//        Thread thread = new Thread(() -> {
//            System.out.println("Worker Thread: " + Thread.currentThread().getName());
//        });
//        thread.start(); //Starts a new thread
//        //thread.run(); calling run() directly is just a normal method call. It does not create a new thread.
//
//        System.out.println("Main thread: " + Thread.currentThread().getName());


    Thread worker = new Thread(()->{
        for(int i=1; i<=5; i++) {
            System.out.println("Worker processing: "+ i);
        }
    });
    worker.start();

    worker.join();

    System.out.println("Worker completed. ");
    System.out.println("Main thread exiting.");
    }

}
