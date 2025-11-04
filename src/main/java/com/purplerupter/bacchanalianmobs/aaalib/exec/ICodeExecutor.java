package com.purplerupter.bacchanalianmobs.aaalib.exec;

import java.util.concurrent.Executor;

public interface ICodeExecutor extends Executor {
    void execute(Runnable command);
}