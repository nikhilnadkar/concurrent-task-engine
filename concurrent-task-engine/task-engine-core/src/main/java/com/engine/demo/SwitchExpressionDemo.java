package com.engine.demo;

import com.engine.model.TaskPriority;

public class SwitchExpressionDemo {
    public static void main(String[] args) {
        TaskPriority priority = TaskPriority.HIGH;

        int retries = switch (priority) {
            case HIGH -> 5;
            case MEDIUM -> 3;
            case LOW -> 1;
        };
        System.out.println("Retries: " + retries);
    }
}
