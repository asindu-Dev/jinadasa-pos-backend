package com.asindu.jinadasa_pos.util;

public final class PhoneUtil {
    private PhoneUtil() {
    }

    /** Keeps only digits, and writes +94 numbers in the local form: "+94 77-123 4567" becomes "0771234567". */
    public static String normalize(String phone) {
        String digits = phone.replaceAll("\\D", "");
        return digits.length() == 11 && digits.startsWith("94") ? "0" + digits.substring(2) : digits;
    }
}
