import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.core.Registration;
import burp.api.montoya.ui.UserInterface;
import burp.api.montoya.ui.hotkey.HotKeyContext;
import services.HotKeyText;
import services.OrganizerNoteSender;
import storages.CategoryStorage;
import storages.NotesStorage;

import java.awt.Frame;

public class OrganizerExtension implements BurpExtension {
    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("Organizer Notes");

        NotesStorage notesStorage = new NotesStorage(api.persistence());
        CategoryStorage categoryStorage = new CategoryStorage(api.persistence());

        UserInterface ui = api.userInterface();
        Frame suiteFrame = ui.swingUtils().suiteFrame();

        OrganizerNotesTab organizerNotesTab = new OrganizerNotesTab(api.logging(), suiteFrame, notesStorage, categoryStorage);
        ui.registerSuiteTab("OrgNotes", organizerNotesTab.getPanel());

        OrganizerNoteSender sender = new OrganizerNoteSender(api.organizer());
        OrganizerNotePicker notePicker = new OrganizerNotePicker(api.logging(), suiteFrame, notesStorage, sender);
        Registration hotKeyRegistration = registerHotKeys(api, notePicker);

        api.extension().registerUnloadingHandler(() -> {
            organizerNotesTab.cancelActiveWorkers();
            if (hotKeyRegistration != null && hotKeyRegistration.isRegistered()) {
                hotKeyRegistration.deregister();
            }
            api.logging().logToOutput("Organizer Notes unloaded!");
        });

        api.logging().logToOutput("Organizer Notes loaded!");
        api.userInterface().registerContextMenuItemsProvider(new SendToOrganizerMenu(api, notesStorage,categoryStorage));
    }

    private Registration registerHotKeys(MontoyaApi api, OrganizerNotePicker notePicker) {
        Registration registration = tryRegisterHotKey(api, HotKeyText.sendNoteHotKey(), notePicker);
        if (registration != null) {
            api.logging().logToOutput("Organizer Notes hotkey registered: "
                    + HotKeyText.sendNoteHotKeyDisplay() + " (HTTP message editor)");
        }
        return registration;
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
