package expert.nbt.nutrimind.contracts.support;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.w3c.dom.NodeList;
import static org.testng.Assert.*;

/** Checks suite membership and method metadata without constructing tests or opening a browser. */
public final class SmokeSuiteDiscoveryTest {
    @Test
    public void suiteContainsEachSmokeIdOnceAndEveryProviderExists() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        NodeList classes = factory.newDocumentBuilder().parse(Path.of("src/test/resources/testng.xml").toFile())
                .getElementsByTagName("class");
        Set<Integer> ids = new HashSet<>();
        Set<String> classNames = new HashSet<>();
        Pattern idPattern = Pattern.compile("^Smoke - (\\d+):");
        for (int index = 0; index < classes.getLength(); index++) {
            String name = classes.item(index).getAttributes().getNamedItem("name").getNodeValue();
            assertTrue(classNames.add(name), "Duplicate suite class");
            assertFalse(name.contains("GoogleAuthenticationStateSetup"), "Manual Google setup must not be in the suite");
            Class<?> testClass = Class.forName(name, false, getClass().getClassLoader());
            Set<String> providers = new HashSet<>();
            for (Class<?> type = testClass; type != null; type = type.getSuperclass()) {
                for (Method method : type.getDeclaredMethods()) {
                    DataProvider provider = method.getAnnotation(DataProvider.class);
                    if (provider != null) providers.add(provider.name().isEmpty() ? method.getName() : provider.name());
                }
            }
            int discovered = 0;
            for (Method method : testClass.getDeclaredMethods()) {
                Test test = method.getAnnotation(Test.class);
                if (test == null) continue;
                Matcher match = idPattern.matcher(test.description());
                assertTrue(match.find(), "Missing Smoke ID on " + method.getName());
                assertTrue(ids.add(Integer.parseInt(match.group(1))), "Duplicate Smoke ID");
                if (!test.dataProvider().isEmpty()) {
                    assertTrue(providers.contains(test.dataProvider()), "Missing data provider for " + method.getName());
                }
                discovered++;
            }
            assertTrue(discovered > 0, "Suite class contains no test methods");
        }
        assertEquals(ids.size(), 100);
        for (int id = 1; id <= 100; id++) assertTrue(ids.contains(id), "Missing Smoke ID " + id);
    }
}
