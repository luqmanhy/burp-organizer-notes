package models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExtensionSettingsTest {
    @Test
    void defaultsAreSensible() {
        ExtensionSettings settings = ExtensionSettings.defaults();

        assertEquals(ExtensionSettings.DEFAULT_HOTKEY, settings.hotkey());
        assertTrue(settings.defaultCategory().isEmpty());
        assertTrue(settings.confirmDelete());
        assertEquals(ExtensionSettings.DEFAULT_MENU_PREVIEW_LENGTH, settings.menuPreviewLength());
        assertFalse(settings.autoBackupEnabled());
        assertEquals(ExtensionSettings.DEFAULT_BACKUP_PATH, settings.autoBackupPath());
    }

    @Test
    void normalizesBlankValues() {
        ExtensionSettings settings = new ExtensionSettings("  ", null, true, 0, false, "  ");

        assertEquals(ExtensionSettings.DEFAULT_HOTKEY, settings.hotkey());
        assertTrue(settings.defaultCategory().isEmpty());
        assertEquals(ExtensionSettings.DEFAULT_MENU_PREVIEW_LENGTH, settings.menuPreviewLength());
        assertEquals(ExtensionSettings.DEFAULT_BACKUP_PATH, settings.autoBackupPath());
    }

    @Test
    void clampsPreviewLength() {
        assertEquals(20, new ExtensionSettings("Ctrl+Alt+O", "", true, 1, false, "/tmp/a.json")
                .menuPreviewLength());
        assertEquals(500, new ExtensionSettings("Ctrl+Alt+O", "", true, 9999, false, "/tmp/a.json")
                .menuPreviewLength());
    }

    @Test
    void trimsValues() {
        ExtensionSettings settings = new ExtensionSettings(" Ctrl+Alt+O ", " API ", true, 100, false, " /tmp/a.json ");

        assertEquals("Ctrl+Alt+O", settings.hotkey());
        assertEquals("API", settings.defaultCategory());
        assertEquals("/tmp/a.json", settings.autoBackupPath());
    }
}
