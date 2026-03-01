package terminal;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import logic.services.SystemService;
import terminal.executors.TerminalExecutors;

public final class App {
    private App() {
    }

    public final static void main() throws InterruptedException, ExecutionException {
        System.out.println("Cross-Platform Fleet Telemetry & Analytics System/Java");
        System.out.println("======================================================\n");

        SystemService systemService = new SystemService();
        Future<Boolean> connectivityTask = TerminalExecutors.getVirtualThreadExecutor().submit(() -> systemService.verifyDatabaseConnectivity());

        System.out.println("Verifying database connectivity...");

        boolean isConnected = connectivityTask.get();
        System.out.println("Database connectivity: " + isConnected);
    }
}
