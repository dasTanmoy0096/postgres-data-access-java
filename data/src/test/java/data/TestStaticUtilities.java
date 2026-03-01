package data;

import org.junit.jupiter.api.Assertions;

public final class TestStaticUtilities {
    private TestStaticUtilities() {
    }

    @SuppressWarnings("AssertEqualsBetweenInconvertibleTypes")
    public static final void assertEquals(int expected, Integer actual) {
        Assertions.assertEquals(expected, actual);
    }

    @SuppressWarnings("AssertEqualsBetweenInconvertibleTypes")
    public static final void assertEquals(long expected, Long actual) {
        Assertions.assertEquals(expected, actual);
    }

    public static final <AnyException extends Exception> void throwAnyException(Exception exception) throws AnyException {
        throw (AnyException) exception;
    }
}
