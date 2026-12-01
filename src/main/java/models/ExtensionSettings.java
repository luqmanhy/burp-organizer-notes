package models;

import java.io.File;

public record ExtensionSettings(String hotkey, String defaultCategory, boolean confirmDelete,
                                int menuPreviewLength, boolean autoBackupEnabled, String autoBackupPath) {
    public static final String DEFAULT_HOTKEY = "Ctrl+Alt+O";
    public static final int DEFAULT_MENU_PREVIEW_LENGTH = 100;
    public static final String DEFAULT_BACKUP_PATH = System.getProperty("user.home")
            + File.separator + "organizer-notes-backup.json";

    public ExtensionSettings {
        hotkey = hotkey == null || hotkey.isBlank() ? DEFAULT_HOTKEY : hotkey.trim();
        defaultCategory = defaultCategory == null ? "" : defaultCategory.trim();
        menuPreviewLength = menuPreviewLength <= 0
                ? DEFAULT_MENU_PREVIEW_LENGTH
                : Math.min(500, Math.max(20, menuPreviewLength));
        autoBackupPath = autoBackupPath == null || autoBackupPath.isBlank()
                ? DEFAULT_BACKUP_PATH
                : autoBackupPath.trim();
    }

    public static ExtensionSettings defaults() {
        return new ExtensionSettings(DEFAULT_HOTKEY, "", true, DEFAULT_MENU_PREVIEW_LENGTH,
                false, DEFAULT_BACKUP_PATH);
    }
}
