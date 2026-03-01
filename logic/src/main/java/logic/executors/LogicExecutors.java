package logic.executors;

import java.util.concurrent.ExecutorService;

import data.executors.DataExecutors;

public final class LogicExecutors {
    private LogicExecutors() {
    }

    private static final ExecutorService VirtualThreadExecutor = DataExecutors.getVirtualThreadExecutor();

    public static final ExecutorService getVirtualThreadExecutor() {
        return VirtualThreadExecutor;
    }
}
