package com.engine.model;

import java.math.BigDecimal;

public record PaymentTask(String taskName,
                          TaskPriority priority,
                          String transactionId,
                          BigDecimal amount) implements ExecutableTask {
}
