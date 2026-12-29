package com.ifels.cfx.splitscreen;

/**
 * Minimal {@code [minInclusive, maxExclusive)} version comparison for mod versions such as
 * {@code "1.8.0+1.21.1"} or {@code "1.8.0-beta.2"}.
 *
 * <p>Only the leading numeric {@code major.minor.patch} part is compared; build metadata and
 * pre-release suffixes are ignored, which matches how the target mods version their 1.20.1/1.21.1
 * builds.</p>
 */
public final class VersionRange {

    private VersionRange() {
    }

    public static boolean contains(String version, String minInclusive, String maxExclusive) {
        int[] actual = parse(version);
        int[] min = parse(minInclusive);
        int[] max = parse(maxExclusive);
        if (actual == null || min == null || max == null) {
            return false;
        }
        return compare(actual, min) >= 0 && compare(actual, max) < 0;
    }

    /**
     * Extracts up to three leading numeric components, padding missing ones with zero.
     * Returns {@code null} when the string does not start with a digit (apart from an optional
     * {@code v} prefix).
     */
    static int[] parse(String version) {
        if (version == null) {
            return null;
        }
        String s = version.trim();
        if (s.startsWith("v") || s.startsWith("V")) {
            s = s.substring(1);
        }
        int[] parts = new int[3];
        int index = 0;
        int value = 0;
        boolean digits = false;
        int i = 0;
        while (i < s.length() && index < 3) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                digits = true;
                int digit = c - '0';
                if (value > (Integer.MAX_VALUE - digit) / 10) {
                    return null;
                }
                value = value * 10 + digit;
                i++;
            } else if (c == '.' && digits) {
                parts[index++] = value;
                value = 0;
                digits = false;
                i++;
            } else {
                break;
            }
        }
        if (digits) {
            parts[index] = value;
        } else if (index == 0) {
            return null;
        } else {
            // Trailing dot without a component, e.g. "1." — treat as invalid.
            return null;
        }
        return parts;
    }

    private static int compare(int[] a, int[] b) {
        for (int i = 0; i < 3; i++) {
            if (a[i] != b[i]) {
                return Integer.compare(a[i], b[i]);
            }
        }
        return 0;
    }
}
