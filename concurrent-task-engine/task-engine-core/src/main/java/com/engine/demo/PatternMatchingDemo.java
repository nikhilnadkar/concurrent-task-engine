package com.engine.demo;

import com.engine.model.EmailTask;
import com.engine.model.ExecutableTask;
import com.engine.model.PaymentTask;
import com.engine.model.TaskPriority;

import java.math.BigDecimal;

public class PatternMatchingDemo {
    public static void main(String[] args) {
        ExecutableTask task = new EmailTask(
                "Welcome Email",
                TaskPriority.HIGH,
                "user@example.com",
                "Welcome!"
        );
        if(task instanceof EmailTask emailTask){
            System.out.println("Recipient: " + emailTask.recipient());
            System.out.println("Subject: " +
                    emailTask.subject());
        }
        ExecutableTask payment = new PaymentTask(
                "Payment Processing",
                TaskPriority.HIGH,
                "TXN-1001",
                new BigDecimal("250.00")
        );
        if (payment instanceof PaymentTask paymentTask) {

            System.out.println("Transaction ID: " +
                    paymentTask.transactionId());

            System.out.println("Amount: " +
                    paymentTask.amount());
        }
    }
}
