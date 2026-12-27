package com.engine.model;

public sealed interface ExecutableTask
    permits EmailTask, PaymentTask, ReportTask {
    String taskName();
    TaskPriority priority();
}
