package com.engine.demo;

import java.util.ArrayList;
import java.util.List;

public class SequencedCollectionDemo {

    public static void main(String[] args) {

        List<String> tasks = new ArrayList<>();

        tasks.add("Task A");
        tasks.add("Task B");
        tasks.add("Task C");

        System.out.println("First: " + tasks.getFirst());
        System.out.println("Last: " + tasks.getLast());

        tasks.addFirst("Urgent Task");
        tasks.addLast("Background Task");

        System.out.println("All tasks: " + tasks);

        System.out.println("Reversed: " +
                tasks.reversed());
    }
}