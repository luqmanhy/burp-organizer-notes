package storages;

import burp.api.montoya.persistence.Persistence;
import burp.api.montoya.persistence.Preferences;
import models.ExtensionSettings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SettingsStorageTest {
    private static final String STORAGE_KEY = "settings_db";

    private Preferences preferences;
    private Persistence persistence;

    @BeforeEach
    void setUp() {
        preferences = mock(Preferences.class);
        persistence = mock(Persistence.class);
        when(persistence.preferences()).thenReturn(preferences);
    }

    @Test
    void returnsDefaultsWhenNoDataIsStored() {
        SettingsStorage storage = new SettingsStorage(persistence);

        assertEquals(ExtensionSettings.defaults(), storage.getSettings());
    }

    @Test
    void returnsDefaultsWhenStoredJsonIsMalformed() {
        when(preferences.getString(STORAGE_KEY)).thenReturn("{");

        SettingsStorage storage = new SettingsStorage(persistence);

        assertEquals(ExtensionSettings.defaults(), storage.getSettings());
    }

    @Test
    void savesAndReloadsSettings() {
        AtomicReference<String> storedValue = new AtomicReference<>();
        when(preferences.getString(STORAGE_KEY)).thenAnswer(invocation -> storedValue.get());
        doAnswer(invocation -> {
            storedValue.set(invocation.getArgument(1));
            return null;
        }).when(preferences).setString(eq(STORAGE_KEY), anyString());

        SettingsStorage storage = new SettingsStorage(persistence);
        ExtensionSettings settings = new ExtensionSettings(
                "Ctrl+Alt+Shift+O", "API", false, 150, true, "/tmp/notes-backup.json");

        storage.save(settings);

        SettingsStorage reloaded = new SettingsStorage(persistence);
        assertEquals(settings, reloaded.getSettings());
    }
}
