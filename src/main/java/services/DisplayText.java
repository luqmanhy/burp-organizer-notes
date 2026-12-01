package services;

public final class DisplayText {
    private static final String HTML_PREFIX = "<html";
    private static final String ZERO_WIDTH_SPACE = "\u200B";

    private DisplayText() {
    }

    public static String toMenuItemText(String text, int maxLength) {
        String singleLine = toSafeText(text).replaceAll("\\s+", " ").trim();
        if (singleLine.length() > maxLength) {
            singleLine = singleLine.substring(0, Math.max(0, maxLength)).trim() + "...";
        }
        return singleLine;
    }

    public static String toSafeText(String text) {
        if (text == null) {
            return "";
        }

        if (text.regionMatches(true, 0, HTML_PREFIX, 0, HTML_PREFIX.length())) {
            return ZERO_WIDTH_SPACE + text;
        }

        return text;
    }
}
