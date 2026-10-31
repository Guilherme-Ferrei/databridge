package com.databridge.connector;

import java.util.regex.Pattern;

public final class SqlIdentifier {
    private static final Pattern SAFE = Pattern.compile("[\\p{L}_][\\p{L}\\p{N}_$]{0,127}");
    private SqlIdentifier() {}
    public static String requireSafe(String value) {
        if (value == null || !SAFE.matcher(value).matches()) throw new IllegalArgumentException("Invalid SQL identifier: " + value);
        return value;
    }
    public static String quote(String identifier, String quote) {
        requireSafe(identifier); String q = quote == null || quote.isBlank() ? "\"" : quote.trim(); return q + identifier + q;
    }
}

