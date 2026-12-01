import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.core.Registration;
import burp.api.montoya.ui.UserInterface;
import burp.api.montoya.ui.hotkey.HotKeyContext;
import models.ExtensionSettings;
import services.AutoBackupService;
import services.HotKeyText;
import services.OrganizerNoteSender;
import storages.CategoryStorage;
import storages.NotesStorage;
import storages.SettingsStorage;

import java.awt.Frame;

public class OrganizerExtension implements BurpExtension {
    private Registration hotKeyRegistration;

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("Organizer Notes");

        SettingsStorage settingsStorage = new SettingsStorage(api.persistence());
        NotesStorage notesStorage = new NotesStorage(api.persistence());
        CategoryStorage categoryStorage = new CategoryStorage(api.persistence());
        AutoBackupService autoBackupService = new AutoBackupService(api.logging());
        notesStorage.setOnSaveListener(() ->
                autoBackupService.backup(notesStorage.getNotes(), settingsStorage.getSettings()));

        UserInterface ui = api.userInterface();
        Frame suiteFrame = ui.swingUtils().suiteFrame();

        OrganizerNotesTab organizerNotesTab = new OrganizerNotesTab(
                api.logging(), suiteFrame, notesStorage, categoryStorage, settingsStorage);
        ui.registerSuiteTab("OrgNotes", organizerNotesTab.getPanel());

        OrganizerNoteSender sender = new OrganizerNoteSender(api.organizer());
        OrganizerNotePicker notePicker = new OrganizerNotePicker(api.logging(), suiteFrame, notesStorage, sender);
        reRegisterHotKey(api, notePicker, settingsStorage.getSettings().hotkey());

        OrgNotesSettingsPanel settingsPanel = new OrgNotesSettingsPanel(
                suiteFrame, settingsStorage, categoryStorage, settings -> {
            organizerNotesTab.applySettings(settings);
            reRegisterHotKey(api, notePicker, settings.hotkey());
            autoBackupService.backup(notesStorage.getNotes(), settings);
        });
        Registration settingsPanelRegistration = ui.registerSettingsPanel(settingsPanel);

        api.extension().registerUnloadingHandler(() -> {
            organizerNotesTab.cancelActiveWorkers();
            autoBackupService.shutdown();
            if (hotKeyRegistration != null && hotKeyRegistration.isRegistered()) {
                hotKeyRegistration.deregister();
            }
            if (settingsPanelRegistration != null && settingsPanelRegistration.isRegistered()) {
                settingsPanelRegistration.deregister();
            }
            api.logging().logToOutput("Organizer Notes unloaded!");
        });

        api.logging().logToOutput("Organizer Notes loaded!");
        api.userInterface().registerContextMenuItemsProvider(
                new SendToOrganizerMenu(api, notesStorage, categoryStorage, settingsStorage));
    }

    private void reRegisterHotKey(MontoyaApi api, OrganizerNotePicker notePicker, String hotKey) {
        if (hotKeyRegistration != null && hotKeyRegistration.isRegistered()) {
            hotKeyRegistration.deregister();
        }

        String registeredHotKey = hotKey;
        Registration registration = tryRegisterHotKey(api, hotKey, notePicker);
        if (registration == null && !ExtensionSettings.DEFAULT_HOTKEY.equals(hotKey)) {
            registration = tryRegisterHotKey(api, ExtensionSettings.DEFAULT_HOTKEY, notePicker);
            if (registration != null) {
                registeredHotKey = ExtensionSettings.DEFAULT_HOTKEY;
            }
        }
        hotKeyRegistration = registration;

        if (registration != null) {
            api.logging().logToOutput("Organizer Notes hotkey registered: "
                    + HotKeyText.display(registeredHotKey) + " (HTTP message editor)");
        }
    }

    private Registration tryRegisterHotKey(MontoyaApi api, String hotKey, OrganizerNotePicker notePicker) {
        try {
            return api.userInterface().registerHotKeyHandler(
                    HotKeyContext.HTTP_MESSAGE_EDITOR,
                    hotKey,
                    notePicker
            );
        } catch (RuntimeException e) {
            api.logging().logToError("Failed to register Organizer Notes hotkey: " + hotKey, e);
            return null;
        }
    }
}
