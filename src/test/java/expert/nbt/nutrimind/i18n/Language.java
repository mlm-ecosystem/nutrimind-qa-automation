package expert.nbt.nutrimind.i18n;

import java.util.List;
import java.util.Locale;

public final class Language {
    public static final Language UK = new Language("UK", Locale.forLanguageTag("uk"));
    public static final Language EN = new Language("EN", Locale.ENGLISH);
    public static final Language RU = new Language("RU", Locale.forLanguageTag("ru"));
    private static final List<Language> SUPPORTED = List.of(UK, EN, RU);

    private final String code;
    private final Locale locale;

    private Language(String code, Locale locale) {
        this.code = code;
        this.locale = locale;
    }

    public String code() { return code; }
    public Locale locale() { return locale; }

    public static Language fromCode(String code) {
        if (code != null) {
            for (Language language : SUPPORTED) {
                if (language.code.equalsIgnoreCase(code.trim())) return language;
            }
        }
        throw new IllegalArgumentException("Unsupported UI language code");
    }

    public static List<Language> supported() { return SUPPORTED; }

    @Override public boolean equals(Object other) {
        return other instanceof Language language && code.equals(language.code);
    }

    @Override public int hashCode() { return code.hashCode(); }

    @Override public String toString() { return code; }
}
