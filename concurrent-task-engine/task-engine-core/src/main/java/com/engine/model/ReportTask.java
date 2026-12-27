package com.engine.model;

public record ReportTask(String taskName,
                         TaskPriority priority,
                         String reportType) implements ExecutableTask {
}
