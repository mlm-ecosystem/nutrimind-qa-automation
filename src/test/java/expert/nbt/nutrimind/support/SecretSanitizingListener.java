package expert.nbt.nutrimind.support;

import expert.nbt.nutrimind.config.TestConfig;
import org.testng.*;

/** Invoked before TestNG/Allure test-result listeners serialize failures. */
public final class SecretSanitizingListener implements IInvokedMethodListener {
    private static final ThreadLocal<SecretRedactor> SNAPSHOT = new ThreadLocal<>();

    public static void setSnapshot(SecretRedactor redactor) { SNAPSHOT.set(redactor); }
    public static void clearSnapshot() { SNAPSHOT.remove(); }

    @Override public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (result.getThrowable() != null) {
            try {
                SecretRedactor redactor = SNAPSHOT.get();
                if (redactor == null) {
                    TestConfig config = TestConfig.load();
                    redactor = new SecretRedactor(config.users(), config.redactionValues());
                }
                result.setThrowable(redactor.sanitize(result.getThrowable()));
            }
            catch (RuntimeException unavailable) {
                result.setThrowable(new IllegalStateException("Failure details hidden: credential filter unavailable"));
            }
        }
    }
}
