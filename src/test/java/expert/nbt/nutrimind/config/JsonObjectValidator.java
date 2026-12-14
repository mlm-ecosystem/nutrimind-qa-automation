package expert.nbt.nutrimind.config;

/** Minimal strict JSON parser for validating local authentication-state files without logging contents. */
public final class JsonObjectValidator {
    private JsonObjectValidator() { }

    public static boolean isObject(String json) {
        return isValidRoot(json, '{');
    }

    public static boolean isStringObject(String json) {
        Parser parser = new Parser(json);
        return parser.parseStringObject();
    }

    private static boolean isValidRoot(String json, char root) {
        Parser parser = new Parser(json);
        return parser.parseAnyRoot(root);
    }

    private static final class Parser {
        private final String source;
        private int index;

        Parser(String source) { this.source = source == null ? "" : source; }

        boolean parseAnyRoot(char expected) {
            try {
                whitespace();
                if (peek() != expected) return false;
                value();
                whitespace();
                return index == source.length();
            } catch (IllegalArgumentException invalidJson) {
                return false;
            }
        }

        boolean parseStringObject() {
            try {
                whitespace();
                require('{');
                whitespace();
                if (take('}')) return end();
                do {
                    whitespace(); string(); whitespace(); require(':'); whitespace(); string(); whitespace();
                } while (take(','));
                require('}');
                return end();
            } catch (IllegalArgumentException invalidJson) {
                return false;
            }
        }

        private void value() {
            whitespace();
            switch (peek()) {
                case '{' -> object();
                case '[' -> array();
                case '"' -> string();
                case 't' -> literal("true");
                case 'f' -> literal("false");
                case 'n' -> literal("null");
                default -> number();
            }
        }

        private void object() {
            require('{'); whitespace();
            if (take('}')) return;
            do { whitespace(); string(); whitespace(); require(':'); value(); whitespace(); }
            while (take(','));
            require('}');
        }

        private void array() {
            require('['); whitespace();
            if (take(']')) return;
            do { value(); whitespace(); } while (take(','));
            require(']');
        }

        private void string() {
            require('"');
            while (index < source.length()) {
                char character = source.charAt(index++);
                if (character == '"') return;
                if (character < 0x20) throw invalid();
                if (character == '\\') {
                    if (index >= source.length()) throw invalid();
                    char escape = source.charAt(index++);
                    if (escape == 'u') {
                        for (int count = 0; count < 4; count++) {
                            if (index >= source.length() || Character.digit(source.charAt(index++), 16) < 0) throw invalid();
                        }
                    } else if ("\"\\/bfnrt".indexOf(escape) < 0) throw invalid();
                }
            }
            throw invalid();
        }

        private void number() {
            int start = index;
            take('-');
            if (take('0')) {
                if (index < source.length() && Character.isDigit(source.charAt(index))) throw invalid();
            } else {
                digits();
            }
            if (take('.')) digits();
            if (take('e') || take('E')) {
                if (!take('+')) take('-');
                digits();
            }
            if (start == index) throw invalid();
        }

        private void digits() {
            int start = index;
            while (index < source.length() && Character.isDigit(source.charAt(index))) index++;
            if (start == index) throw invalid();
        }

        private void literal(String value) {
            if (!source.startsWith(value, index)) throw invalid();
            index += value.length();
        }

        private boolean end() { whitespace(); return index == source.length(); }
        private char peek() { return index < source.length() ? source.charAt(index) : '\0'; }
        private boolean take(char character) {
            if (peek() != character) return false;
            index++;
            return true;
        }
        private void require(char character) { if (!take(character)) throw invalid(); }
        private void whitespace() { while (index < source.length() && " \t\r\n".indexOf(source.charAt(index)) >= 0) index++; }
        private IllegalArgumentException invalid() { return new IllegalArgumentException(); }
    }
}
