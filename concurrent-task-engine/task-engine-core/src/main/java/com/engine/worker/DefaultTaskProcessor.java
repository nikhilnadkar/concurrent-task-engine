package com.engine.worker;

import com.engine.model.EmailTask;
import com.engine.model.ExecutableTask;
import com.engine.model.PaymentTask;
import com.engine.model.ReportTask;

public class DefaultTaskProcessor implements TaskProcessor {

    @Override
    public void execute(ExecutableTask task) throws Exception {
        if(task instanceof EmailTask emailTask) {
            System.out.println(Thread.currentThread().getName()
                            + " sending email to "
                            + emailTask.recipient());

            Thread.sleep(1000);

        } else if (task instanceof PaymentTask paymentTask) {
            System.out.println(Thread.currentThread().getName()
                    + " processing payment "
                    + paymentTask.transactionId()
                    + " amount "
                    +  paymentTask.amount());

            Thread.sleep(1000);
        } else if(task instanceof ReportTask reportTask) {
            System.out.println(
                    Thread.currentThread().getName()
                            + " generating "
                            + reportTask.reportType()
                            + " report");
            Thread.sleep(1000);
        } else {
            throw new IllegalArgumentException("Unsupported task type: "
                    + task.getClass().getName());
        }
    }
}

