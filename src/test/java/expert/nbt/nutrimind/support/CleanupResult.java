package expert.nbt.nutrimind.support;

import org.testng.IHookCallBack;
import org.testng.ITestResult;

/** Runs cleanup before TestNG and Allure finalize the test result. */
public final class CleanupResult {
    private CleanupResult() { }

    public static void run(IHookCallBack callback, ITestResult result, SecretRedactor redactor, Runnable beforeFailureCleanup) {
        callback.runTestMethod(result);
        if (result.getThrowable() != null) beforeFailureCleanup.run();
        try {
            RoomCleanup.cleanup();
        } catch (RuntimeException cleanupFailure) {
            Throwable safeFailure = redactor.sanitize(cleanupFailure);
            if (result.getThrowable() != null) {
                result.getThrowable().addSuppressed(safeFailure);
            } else {
                result.setThrowable(safeFailure);
                result.setStatus(ITestResult.FAILURE);
            }
        }
    }
}
