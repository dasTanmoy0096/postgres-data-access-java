package logic.services;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import logic.executors.LogicExecutors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class SystemServiceTests {
    public SystemServiceTests() {
    }

    @Test
    public final void verifyDatabaseConnectivity_ShouldSucceed_WhenCalledMultipleTimes() throws InterruptedException, ExecutionException {
        SystemService systemService = new SystemService();

        Future<Boolean> firstTask = LogicExecutors.getVirtualThreadExecutor().submit(() -> systemService.verifyDatabaseConnectivity());
        Future<Boolean> secondTask = LogicExecutors.getVirtualThreadExecutor().submit(() -> systemService.verifyDatabaseConnectivity());
        Future<Boolean> thirdTask = LogicExecutors.getVirtualThreadExecutor().submit(() -> systemService.verifyDatabaseConnectivity());

        boolean firstResult = firstTask.get();
        boolean secondResult = secondTask.get();
        boolean thirdResult = thirdTask.get();

        Assertions.assertTrue(firstResult);
        Assertions.assertTrue(secondResult);
        Assertions.assertTrue(thirdResult);
    }
}
