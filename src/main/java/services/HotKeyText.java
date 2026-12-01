package services;

import java.util.Locale;

public final class HotKeyText {
    private static final boolean MAC = System.getProperty("os.name", "")
            .toLowerCase(Locale.ROOT)
            .startsWith("mac");

    private HotKeyText() {
    }

    public static String sendNoteHotKey() {
        return "Ctrl+Alt+O";
    }

    public static String sendNoteHotKeyDisplay() {
        return MAC ? "Cmd+Option+O" : "Ctrl+Alt+O";
    }

    public static boolean isMac() {
        return MAC;
    }
}
