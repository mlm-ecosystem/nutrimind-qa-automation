package expert.nbt.nutrimind.support;

import java.util.List;
import org.testng.IAlterSuiteListener;
import org.testng.xml.XmlSuite;

public final class SuiteThreadCountListener implements IAlterSuiteListener {
    @Override public void alter(List<XmlSuite> suites) {
        String value = System.getProperty("threads", System.getenv("TEST_THREADS"));
        if (value == null || value.isBlank()) return;
        int threads = Integer.parseInt(value);
        if (threads < 1) throw new IllegalArgumentException("threads must be positive");
        suites.forEach(suite -> suite.setThreadCount(threads));
    }
}
