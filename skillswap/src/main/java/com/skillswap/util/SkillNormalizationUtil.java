package com.skillswap.util;

import java.util.Locale;

public final class SkillNormalizationUtil {

    private SkillNormalizationUtil() {
    }

    public static String normalize(String rawName) {
        if (rawName == null) {
            return "";
        }
        return rawName.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }

    public static String cleanDisplay(String rawName) {
        if (rawName == null) {
            return "";
        }
        return rawName.trim().replaceAll("\\s+", " ");
    }
}
