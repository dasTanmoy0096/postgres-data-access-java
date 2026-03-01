package data.fixtures;

import java.util.concurrent.ExecutionException;

public interface TestDataLifetime extends AutoCloseable {
    public abstract void open() throws InterruptedException, ExecutionException;
}
