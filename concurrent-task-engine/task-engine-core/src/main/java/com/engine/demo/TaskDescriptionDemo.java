package com.engine.demo;

import com.engine.model.*;

import java.math.BigDecimal;

public class TaskDescriptionDemo {

    public static String describe(ExecutableTask task) {

        return switch (task) {

            case EmailTask email ->
                    "Email to " + email.recipient();

            case PaymentTask payment ->
                    "Payment of " + payment.amount();

            case ReportTask report ->
                    "Report type: " + report.reportType();

        };
    }

    public static void main(String[] args) {

        ExecutableTask email = new EmailTask(
                "Welcome",
                TaskPriority.HIGH,
                "user@example.com",
                "Welcome"
        );

        ExecutableTask payment = new PaymentTask(
                "Payment",
                TaskPriority.MEDIUM,
                "TXN-1002",
                new BigDecimal("500.00")
        );

        ExecutableTask report = new ReportTask(
                "Monthly Report",
                TaskPriority.LOW,
                "FINANCIAL"
        );

        System.out.println(describe(email));
        System.out.println(describe(payment));
        System.out.println(describe(report));
    }
}