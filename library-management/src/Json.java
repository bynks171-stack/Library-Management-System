import java.util.*;

/**
 * Minimal strict JSON reader/writer for the library's own simple data format.
 */
public final class Json {
    private Json() {}

    public static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 32) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }

        return out.append('"').toString();
    }

    public static Object parse(String text) {
        Parser p = new Parser(text);
        Object value = p.value();
        p.ws();

        if (p.pos != text.length()) {
            throw new IllegalArgumentException("Trailing JSON content");
        }

        return value;
    }

    private static final class Parser {
        private final String s;
        private int pos;

        Parser(String s) {
            this.s = s;
        }

        void ws() {
            while (
                pos < s.length()
                && Character.isWhitespace(s.charAt(pos))
            ) {
                pos++;
            }
        }

        boolean eat(char c) {
            ws();

            if (pos < s.length() && s.charAt(pos) == c) {
                pos++;
                return true;
            }

            return false;
        }

        void expect(char c) {
            if (!eat(c)) {
                throw new IllegalArgumentException(
                    "Expected '" + c + "' at " + pos
                );
            }
        }

        Object value() {
            ws();

            if (pos >= s.length()) {
                throw new IllegalArgumentException(
                    "Unexpected end of JSON"
                );
            }

            char c = s.charAt(pos);

            if (c == '"') {
                return string();
            }

            if (c == '{') {
                pos++;
                Map<String, Object> map = new LinkedHashMap<>();

                if (eat('}')) {
                    return map;
                }

                do {
                    String key = string();
                    expect(':');

                    if (map.putIfAbsent(key, value()) != null) {
                        throw new IllegalArgumentException("Duplicate key");
                    }
                } while (eat(','));

                expect('}');
                return map;
            }

            if (c == '[') {
                pos++;
                List<Object> list = new ArrayList<>();

                if (eat(']')) {
                    return list;
                }

                do {
                    list.add(value());
                } while (eat(','));

                expect(']');
                return list;
            }

            if (s.startsWith("null", pos)) {
                pos += 4;
                return null;
            }

            if (c == '-' || Character.isDigit(c)) {
                int start = pos;

                if (c == '-') {
                    pos++;
                }

                while (
                    pos < s.length()
                    && Character.isDigit(s.charAt(pos))
                ) {
                    pos++;
                }

                try {
                    return Long.parseLong(s.substring(start, pos));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                        "Invalid JSON number"
                    );
                }
            }

            throw new IllegalArgumentException(
                "Unexpected JSON token at " + pos
            );
        }

        String string() {
            ws();
            expect('"');
            StringBuilder b = new StringBuilder();

            while (pos < s.length()) {
                char c = s.charAt(pos++);

                if (c == '"') {
                    return b.toString();
                }

                if (c == '\\') {
                    if (pos >= s.length()) {
                        throw new IllegalArgumentException("Bad escape");
                    }

                    char e = s.charAt(pos++);

                    switch (e) {
                        case '"' -> b.append('"');
                        case '\\' -> b.append('\\');
                        case '/' -> b.append('/');
                        case 'n' -> b.append('\n');
                        case 'r' -> b.append('\r');
                        case 't' -> b.append('\t');
                        case 'b' -> b.append('\b');
                        case 'f' -> b.append('\f');
                        case 'u' -> {
                            if (pos + 4 > s.length()) {
                                throw new IllegalArgumentException(
                                    "Bad Unicode escape"
                                );
                            }

                            try {
                                b.append(
                                    (char) Integer.parseInt(
                                        s.substring(pos, pos + 4),
                                        16
                                    )
                                );
                            } catch (NumberFormatException ex) {
                                throw new IllegalArgumentException(
                                    "Bad Unicode escape"
                                );
                            }

                            pos += 4;
                        }
                        default -> throw new IllegalArgumentException(
                            "Bad JSON escape"
                        );
                    }
                } else {
                    if (c < 32) {
                        throw new IllegalArgumentException(
                            "Control character in string"
                        );
                    }

                    b.append(c);
                }
            }

            throw new IllegalArgumentException(
                "Unterminated JSON string"
            );
        }
    }

    public static Map<String, Object> object(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("Expected JSON object");
        }

        Map<String, Object> result = new LinkedHashMap<>();

        for (var entry : map.entrySet()) {
            if (!(entry.getKey() instanceof String key)) {
                throw new IllegalArgumentException("Invalid key");
            }

            result.put(key, entry.getValue());
        }

        return result;
    }

    public static String string(Map<String, Object> map, String key) {
        if (!(map.get(key) instanceof String s)) {
            throw new IllegalArgumentException("Invalid field: " + key);
        }

        return s;
    }

    public static int integer(Map<String, Object> map, String key) {
        if (!(map.get(key) instanceof Long n)) {
            throw new IllegalArgumentException("Invalid field: " + key);
        }

        return Math.toIntExact(n);
    }
}
