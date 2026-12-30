package com.asindu.jinadasa_pos.util;

import com.asindu.jinadasa_pos.exception.BusinessRuleException;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

public final class ImageUtil {
    private static final int MAX_BYTES = 1024 * 1024;

    private ImageUtil() {
    }

    /** Returns the content type of a photo that may be saved. */
    public static String check(byte[] data) {
        if (data.length > MAX_BYTES) {
            throw new BusinessRuleException("The photo must be smaller than 1 MB.");
        }
        return contentType(data).orElseThrow(() -> new BusinessRuleException("Choose a JPEG, PNG or WebP photo."));
    }

    /** Reads the type from the first bytes, because a file name or header can be wrong. SVG can hold scripts, so it is not accepted. */
    public static Optional<String> contentType(byte[] data) {
        if (startsWith(data, 0, "\u00FF\u00D8\u00FF")) {
            return Optional.of("image/jpeg");
        }
        if (startsWith(data, 0, "\u0089PNG\r\n\u001A\n")) {
            return Optional.of("image/png");
        }
        if (startsWith(data, 0, "RIFF") && startsWith(data, 8, "WEBP")) {
            return Optional.of("image/webp");
        }
        return Optional.empty();
    }

    private static boolean startsWith(byte[] data, int offset, String text) {
        byte[] expected = text.getBytes(StandardCharsets.ISO_8859_1);
        return data.length >= offset + expected.length
                && java.util.Arrays.equals(data, offset, offset + expected.length, expected, 0, expected.length);
    }
}
