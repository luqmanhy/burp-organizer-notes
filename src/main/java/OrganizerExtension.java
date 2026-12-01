import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.ui.UserInterface;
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

        api.extension().registerUnloadingHandler(() -> {
            organizerNotesTab.cancelActiveWorkers();
            api.logging().logToOutput("Organizer Notes unloaded!");
        });

        api.logging().logToOutput("Organizer Notes loaded!");
        api.userInterface().registerContextMenuItemsProvider(new SendToOrganizerMenu(api, notesStorage,categoryStorage));
    }
}
