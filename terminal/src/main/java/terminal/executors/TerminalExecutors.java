package terminal.executors;

import java.util.concurrent.ExecutorService;

import logic.executors.LogicExecutors;

public final class TerminalExecutors {
    private TerminalExecutors() {
    }

    private static final ExecutorService VirtualThreadExecutor = LogicExecutors.getVirtualThreadExecutor();

    public static final ExecutorService getVirtualThreadExecutor() {
        return VirtualThreadExecutor;
    }
}
