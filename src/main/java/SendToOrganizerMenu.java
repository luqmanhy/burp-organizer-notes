import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;
import models.Category;
import models.Notes;
import services.DisplayText;
import services.OrganizerNoteSender;
import storages.CategoryStorage;
import storages.NotesStorage;
import storages.SettingsStorage;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class SendToOrganizerMenu implements ContextMenuItemsProvider {
    private final OrganizerNoteSender sender;
    private final Frame parentFrame;
    private final NotesStorage notesStorage;
    private final CategoryStorage categoryStorage;
    private final SettingsStorage settingsStorage;

    public SendToOrganizerMenu(MontoyaApi api, NotesStorage notesStorage, CategoryStorage categoryStorage,
                               SettingsStorage settingsStorage) {
        this.sender = new OrganizerNoteSender(api.organizer());
        this.parentFrame = api.userInterface().swingUtils().suiteFrame();
        this.notesStorage = notesStorage;
        this.categoryStorage = categoryStorage;
        this.settingsStorage = settingsStorage;
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        if (!hasRequestContext(event)) {
            return List.of();
        }

        List<Component> menuItems = new ArrayList<>();

        List<Category> categories = new ArrayList<>(categoryStorage.getCategories());
        List<Notes> notesUncategorized = new ArrayList<>(notesStorage.getNotesUncategorized());

        if (categories.isEmpty() && notesUncategorized.isEmpty()) {
            JMenuItem noNotesItem = new JMenuItem("No notes available.");
            noNotesItem.setEnabled(false);
            menuItems.add(noNotesItem);
        } else {
            if (!categories.isEmpty()) {
                categories.sort(Comparator.comparing(Category::category));
                for (Category category : categories) {
                    JMenu subMenu = new JMenu(DisplayText.toMenuItemText(
                            category.category(), settingsStorage.getSettings().menuPreviewLength()));
                    List<Notes> notesByCategory = new ArrayList<>(notesStorage.getNotesByCategory(category.category()));
                    if (notesByCategory.isEmpty()) {
                        JMenuItem noNotesItem = new JMenuItem("No notes available.");
                        noNotesItem.setEnabled(false);
                        subMenu.add(noNotesItem);
                    } else {
                        notesByCategory.sort(Comparator.comparing(Notes::notes));
                        for (Notes note : notesByCategory) {
                            subMenu.add(buildNoteMenuItem(event, note));
                        }
                    }
                    menuItems.add(subMenu);
                }
            }

            if (!notesUncategorized.isEmpty()) {
                notesUncategorized.sort(Comparator.comparing(Notes::notes));
                for (Notes note : notesUncategorized) {
                    menuItems.add(buildNoteMenuItem(event, note));
                }
            }
        }
        return menuItems;
    }

    private boolean hasRequestContext(ContextMenuEvent event) {
        List<HttpRequestResponse> selectedRequests = event.selectedRequestResponses();
        if (selectedRequests != null && !selectedRequests.isEmpty()) {
            return true;
        }

        return event.messageEditorRequestResponse() != null
                && event.messageEditorRequestResponse().isPresent();
    }

    private JMenuItem buildNoteMenuItem(ContextMenuEvent event, Notes note) {
        JMenuItem menuItem = new JMenuItem(DisplayText.toMenuItemText(
                note.notes(), settingsStorage.getSettings().menuPreviewLength()));
        menuItem.addActionListener(e -> sendSelectedRequests(event, note));
        return menuItem;
    }

    private void sendSelectedRequests(ContextMenuEvent event, Notes note) {
        List<HttpRequestResponse> selectedRequests = event.selectedRequestResponses();
        if (selectedRequests != null && !selectedRequests.isEmpty()) {
            for (HttpRequestResponse requestResponse : selectedRequests) {
                sendToOrganizerWithNotes(requestResponse, note);
            }
            notesStorage.markUsed(note.id());
        } else if (event.messageEditorRequestResponse().isPresent()) {
            sendToOrganizerWithNotes(event.messageEditorRequestResponse().get().requestResponse(), note);
            notesStorage.markUsed(note.id());
        } else {
            JOptionPane.showMessageDialog(parentFrame, "No request or response selected.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void sendToOrganizerWithNotes(HttpRequestResponse requestResponse, Notes note) {
        sender.send(note, requestResponse);
    }
}
