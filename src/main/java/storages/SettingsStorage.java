package storages;

import burp.api.montoya.persistence.Persistence;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import models.ExtensionSettings;

public class SettingsStorage {
    private static final String STORAGE_KEY = "settings_db";

    private final Persistence persistence;
    private ExtensionSettings settings;

    public SettingsStorage(Persistence persistence) {
        this.persistence = persistence;
        this.settings = loadSettings();
    }

    public ExtensionSettings getSettings() {
        return settings;
    }

    public void save(ExtensionSettings newSettings) {
        settings = newSettings == null ? ExtensionSettings.defaults() : newSettings;
        persistence.preferences().setString(STORAGE_KEY, new Gson().toJson(settings));
    }

    private ExtensionSettings loadSettings() {
        String savedData = persistence.preferences().getString(STORAGE_KEY);
        if (savedData == null || savedData.isEmpty()) {
            return ExtensionSettings.defaults();
        }

        try {
            ExtensionSettings loaded = new Gson().fromJson(savedData, ExtensionSettings.class);
            return loaded == null ? ExtensionSettings.defaults() : loaded;
        } catch (JsonSyntaxException e) {
            return ExtensionSettings.defaults();
        }
    }
}
