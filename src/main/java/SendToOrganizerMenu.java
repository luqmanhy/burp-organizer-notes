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

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class SendToOrganizerMenu implements ContextMenuItemsProvider {
    private static final int MENU_TEXT_LENGTH = 100;

    private final OrganizerNoteSender sender;
    private final Frame parentFrame;
    private final NotesStorage notesStorage;
    private final CategoryStorage categoryStorage;

    public SendToOrganizerMenu(MontoyaApi api, NotesStorage notesStorage, CategoryStorage categoryStorage) {
        this.sender = new OrganizerNoteSender(api.organizer());
        this.parentFrame = api.userInterface().swingUtils().suiteFrame();
        this.notesStorage = notesStorage;
        this.categoryStorage = categoryStorage;
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        List<Component> menuItems = new ArrayList<>();

        List<Category> categories = new ArrayList<>(categoryStorage.getCategories());
        List<Notes> notesUncategorized = new ArrayList<>(notesStorage.getNotesUncategorized());

        if (categories.isEmpty() && notesUncategorized.isEmpty()) {
            JMenuItem noNotesItem = new JMenuItem("No notes available");
            noNotesItem.setEnabled(false);
            menuItems.add(noNotesItem);
        } else {
            if (!categories.isEmpty()) {
                categories.sort(Comparator.comparing(Category::category));
                for (Category category : categories) {
                    JMenu subMenu = new JMenu(DisplayText.toMenuItemText(category.category(), MENU_TEXT_LENGTH));
                    List<Notes> notesByCategory = new ArrayList<>(notesStorage.getNotesByCategory(category.category()));
                    if (notesByCategory.isEmpty()) {
                        JMenuItem noNotesItem = new JMenuItem("No notes available");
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

    private JMenuItem buildNoteMenuItem(ContextMenuEvent event, Notes note) {
        JMenuItem menuItem = new JMenuItem(DisplayText.toMenuItemText(note.notes(), MENU_TEXT_LENGTH));
        menuItem.addActionListener(e -> sendSelectedRequests(event, note));
        return menuItem;
    }

    private void sendSelectedRequests(ContextMenuEvent event, Notes note) {
        List<HttpRequestResponse> selectedRequests = event.selectedRequestResponses();
        if (selectedRequests != null && !selectedRequests.isEmpty()) {
            for (HttpRequestResponse requestResponse : selectedRequests) {
                sendToOrganizerWithNotes(requestResponse, note);
            }
        } else if (event.messageEditorRequestResponse().isPresent()) {
            sendToOrganizerWithNotes(event.messageEditorRequestResponse().get().requestResponse(), note);
        } else {
            JOptionPane.showMessageDialog(parentFrame, "No request responses selected", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void sendToOrganizerWithNotes(HttpRequestResponse requestResponse, Notes note) {
        sender.send(note, requestResponse);
    }
}
