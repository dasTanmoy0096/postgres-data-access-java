package data.fixtures;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

public final class TestDataInjector implements ParameterResolver {
    public TestDataInjector() {
    }

    public final boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return TestDataFixture.class.equals(parameterContext.getParameter().getType());
    }

    public final Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        return TestDataLifetimeManager.getTestDataFixture(TestDataFixture.class);
    }
}
