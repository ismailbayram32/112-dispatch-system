package com.merkez112.dispatch.util;

public final class KvkkMaskUtils {

    private KvkkMaskUtils() {}

    // "Ahmet Yılmaz" → "A*** Y***"
    public static String maskName(String name) {
        if (name == null || name.isBlank()) return "***";
        String[] parts = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(part.charAt(0)).append("***");
        }
        return sb.toString();
    }

    // "05321234567" → "0532***4567"
    public static String maskPhone(String phone) {
        if (phone == null || phone.isBlank()) return "***";
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() < 4) return "***";
        return digits.substring(0, Math.min(4, digits.length() - 4))
                + "***"
                + digits.substring(digits.length() - 4);
    }
}
