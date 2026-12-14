package expert.nbt.nutrimind.i18n;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;

public final class UiText {
    private static final String RESOURCE_PREFIX = "/i18n/ui_";
    private final Properties texts;

    public UiText(Language language) {
        String resource = RESOURCE_PREFIX + language.locale().getLanguage() + ".properties";
        try (InputStream input = UiText.class.getResourceAsStream(resource)) {
            if (input == null) throw new IllegalStateException("Missing UI text resource for " + language.code());
            texts = new Properties();
            try (PushbackReader reader = new PushbackReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                int first = reader.read();
                if (first != -1 && first != '\uFEFF') reader.unread(first);
                texts.load(reader);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read UI text resource for " + language.code(), exception);
        }
    }

    public String text(String key) {
        String value = texts.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing non-empty UI text key: " + key);
        }
        return value;
    }

    public Set<String> keys() { return new TreeSet<>(texts.stringPropertyNames()); }
}
