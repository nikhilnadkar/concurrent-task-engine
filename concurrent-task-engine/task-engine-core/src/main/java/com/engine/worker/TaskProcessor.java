package com.engine.worker;

import com.engine.model.ExecutableTask;

public interface TaskProcessor {
    void execute(ExecutableTask task) throws Exception;
}
