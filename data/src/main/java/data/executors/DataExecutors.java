package data.executors;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class DataExecutors {
    private DataExecutors() {
    }

    private static final ExecutorService VirtualThreadExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public static final ExecutorService getVirtualThreadExecutor() {
        return VirtualThreadExecutor;
    }
}
