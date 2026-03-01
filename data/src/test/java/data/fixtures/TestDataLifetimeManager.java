package data.fixtures;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import data.TestStaticUtilities;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestPlan;

public final class TestDataLifetimeManager implements TestExecutionListener {
    public TestDataLifetimeManager() {
    }

    private static HashMap<Class<? extends TestDataLifetime>, TestDataLifetime> testDataFixtureCache = new HashMap<>(
        Map.ofEntries(
            Map.entry(TestDataFixture.class, new TestDataFixture())
        )
    );

    public static final TestDataLifetime getTestDataFixture(Class<? extends TestDataLifetime> key) {
        return testDataFixtureCache.get(key);
    }

    @Override
    public final void testPlanExecutionStarted(TestPlan testPlan) {
        for (TestDataLifetime fixture : testDataFixtureCache.values()) {
            try {
                fixture.open();
            } catch (InterruptedException | ExecutionException exception) {
                TestStaticUtilities.throwAnyException(exception);
            }
        }
    }

    @Override
    public final void testPlanExecutionFinished(TestPlan testPlan) {
        for (TestDataLifetime fixture : testDataFixtureCache.values()) {
            try {
                fixture.close();
            } catch (Exception exception) {
                TestStaticUtilities.throwAnyException(exception);
            }
        }
        testDataFixtureCache = null;
    }
}
