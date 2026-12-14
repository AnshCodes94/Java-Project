package com.util;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Json {
    private Json() {
    }

    public static String stringify(Object obj) {
        if (obj == null) {
            return "null";
        }
        if (obj instanceof String) {
            return quote((String) obj);
        }
        if (obj instanceof BigDecimal) {
            return ((BigDecimal) obj).stripTrailingZeros().toPlainString();
        }
        if (obj instanceof Number || obj instanceof Boolean) {
            return obj.toString();
        }
        if (obj instanceof Timestamp) {
            return quote(((Timestamp) obj).toInstant().toString());
        }
        if (obj instanceof LocalDateTime) {
            return quote(((LocalDateTime) obj).toInstant(ZoneOffset.UTC).toString());
        }
        if (obj instanceof java.sql.Date || obj instanceof LocalDate) {
            return quote(obj.toString());
        }
        if (obj instanceof Map<?, ?> map) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) {
                    sb.append(",");
                }
                sb.append(quote(String.valueOf(entry.getKey())));
                sb.append(":");
                sb.append(stringify(entry.getValue()));
                first = false;
            }
            sb.append("}");
            return sb.toString();
        }
        if (obj instanceof List<?> list) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Object item : list) {
                if (!first) {
                    sb.append(",");
                }
                sb.append(stringify(item));
                first = false;
            }
            sb.append("]");
            return sb.toString();
        }
        return quote(obj.toString());
    }

    private static String quote(String text) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        sb.append("\"");
        return sb.toString();
    }

    public static Map<String, Object> parseObject(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new LinkedHashMap<>();
        }
        Reader reader = new Reader(json.trim());
        return reader.parseObject();
    }

    private static class Reader {
        private final String json;
        private int position;

        Reader(String json) {
            this.json = json;
        }

        Map<String, Object> parseObject() {
            Map<String, Object> result = new LinkedHashMap<>();
            skipSpaces();
            if (position >= json.length() || json.charAt(position) != '{') {
                throw new ValidationException("Invalid JSON object.");
            }
            position++;
            skipSpaces();
            if (position < json.length() && json.charAt(position) == '}') {
                position++;
                return result;
            }
            while (position < json.length()) {
                skipSpaces();
                String key = parseString();
                skipSpaces();
                if (position >= json.length() || json.charAt(position) != ':') {
                    throw new ValidationException("Expected ':' in JSON object.");
                }
                position++;
                skipSpaces();
                result.put(key, parseValue());
                skipSpaces();
                if (position < json.length() && json.charAt(position) == ',') {
                    position++;
                } else if (position < json.length() && json.charAt(position) == '}') {
                    position++;
                    return result;
                } else {
                    throw new ValidationException("Malformed JSON object.");
                }
            }
            throw new ValidationException("Unterminated JSON object.");
        }

        private Object parseValue() {
            skipSpaces();
            if (position >= json.length()) {
                throw new ValidationException("Unexpected end of JSON.");
            }
            char ch = json.charAt(position);
            if (ch == '{') {
                return parseObject();
            }
            if (ch == '[') {
                return parseArray();
            }
            if (ch == '"') {
                return parseString();
            }
            if (ch == 't' || ch == 'f') {
                return parseBoolean();
            }
            if (ch == 'n') {
                if (json.startsWith("null", position)) {
                    position += 4;
                    return null;
                }
                throw new ValidationException("Invalid JSON literal.");
            }
            if (ch == '-' || Character.isDigit(ch)) {
                return parseNumber();
            }
            throw new ValidationException("Unexpected token in JSON.");
        }

        private List<Object> parseArray() {
            List<Object> result = new ArrayList<>();
            position++;
            skipSpaces();
            if (position < json.length() && json.charAt(position) == ']') {
                position++;
                return result;
            }
            while (position < json.length()) {
                skipSpaces();
                result.add(parseValue());
                skipSpaces();
                if (position < json.length() && json.charAt(position) == ',') {
                    position++;
                } else if (position < json.length() && json.charAt(position) == ']') {
                    position++;
                    return result;
                } else {
                    throw new ValidationException("Malformed JSON array.");
                }
            }
            throw new ValidationException("Unterminated JSON array.");
        }

        private String parseString() {
            if (position >= json.length() || json.charAt(position) != '"') {
                throw new ValidationException("Expected JSON string.");
            }
            position++;
            StringBuilder sb = new StringBuilder();
            while (position < json.length()) {
                char ch = json.charAt(position++);
                if (ch == '"') {
                    return sb.toString();
                }
                if (ch == '\\' && position < json.length()) {
                    char next = json.charAt(position++);
                    switch (next) {
                        case '"', '\\', '/' -> sb.append(next);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (position + 4 <= json.length()) {
                                String hex = json.substring(position, position + 4);
                                sb.append((char) Integer.parseInt(hex, 16));
                                position += 4;
                            }
                        }
                        default -> sb.append(next);
                    }
                } else {
                    sb.append(ch);
                }
            }
            throw new ValidationException("Unterminated JSON string.");
        }

        private Boolean parseBoolean() {
            if (json.startsWith("true", position)) {
                position += 4;
                return Boolean.TRUE;
            }
            if (json.startsWith("false", position)) {
                position += 5;
                return Boolean.FALSE;
            }
            throw new ValidationException("Invalid boolean in JSON.");
        }

        private Number parseNumber() {
            int start = position;
            boolean decimal = false;
            if (json.charAt(position) == '-') {
                position++;
            }
            while (position < json.length()) {
                char ch = json.charAt(position);
                if (Character.isDigit(ch)) {
                    position++;
                } else if (ch == '.' || ch == 'e' || ch == 'E') {
                    decimal = true;
                    position++;
                } else {
                    break;
                }
            }
            String value = json.substring(start, position);
            return decimal ? Double.parseDouble(value) : Long.parseLong(value);
        }

        private void skipSpaces() {
            while (position < json.length() && Character.isWhitespace(json.charAt(position))) {
                position++;
            }
        }
    }
}
