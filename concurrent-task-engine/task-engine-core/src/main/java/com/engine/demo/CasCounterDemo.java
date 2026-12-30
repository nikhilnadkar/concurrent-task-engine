package com.engine.demo;

import java.util.concurrent.atomic.AtomicInteger;

public class CasCounterDemo {
    public static void main(String[] args) {
        AtomicInteger counter = new AtomicInteger(10);

        boolean firstAttempt = counter.compareAndSet(10,11);
        System.out.println("First attempt: " + firstAttempt);
        System.out.println("Current value: " + counter.get());

        boolean secondAttempt = counter.compareAndSet(10, 12);
        System.out.println("Second attempt: " + secondAttempt);
        System.out.println("Current value: " + counter.get());
    }
}
