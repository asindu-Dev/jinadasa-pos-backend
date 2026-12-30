package com.asindu.jinadasa_pos.util;

import java.util.Locale;

public final class TextUtil {
    private TextUtil() {
    }

    /** Usernames are not case sensitive. */
    public static String username(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    /** Trims optional text and turns blank text into null. */
    public static String optional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
