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
        return display(sendNoteHotKey());
    }

    public static String display(String hotKey) {
        if (!MAC || hotKey == null) {
            return hotKey;
        }
        return hotKey.replace("Ctrl", "Cmd").replace("Alt", "Option");
    }

    public static boolean isMac() {
        return MAC;
    }
}
