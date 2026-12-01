import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.logging.Logging;
import burp.api.montoya.ui.hotkey.HotKeyEvent;
import burp.api.montoya.ui.hotkey.HotKeyHandler;
import models.Notes;
import services.OrganizerNoteSender;
import storages.NotesStorage;

import javax.swing.*;
import java.awt.Frame;
import java.util.List;

public class OrganizerNotePicker implements HotKeyHandler {
    private final Logging logging;
    private final Frame parentFrame;
    private final NotesStorage notesStorage;
    private final OrganizerNoteSender sender;

    public OrganizerNotePicker(Logging logging, Frame parentFrame, NotesStorage notesStorage, OrganizerNoteSender sender) {
        this.logging = logging;
        this.parentFrame = parentFrame;
        this.notesStorage = notesStorage;
        this.sender = sender;
    }

    @Override
    public void handle(HotKeyEvent event) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> handle(event));
            return;
        }

        List<HttpRequestResponse> requestResponses = resolveRequestResponses(event);
        if (requestResponses.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "No request or response selected.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Notes> notes = List.copyOf(notesStorage.getNotes());
        if (notes.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "No notes available.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        NotePickerDialog dialog = new NotePickerDialog(parentFrame, notes, notesStorage);
        Notes selectedNote = dialog.showDialog();
        if (selectedNote == null) {
            return;
        }

        sender.send(selectedNote, requestResponses);
        notesStorage.markUsed(selectedNote.id());
        logging.logToOutput("Organizer Notes: note sent to Organizer.");
    }

    private List<HttpRequestResponse> resolveRequestResponses(HotKeyEvent event) {
        return event.messageEditorRequestResponse()
                .map(editor -> List.of(editor.requestResponse()))
                .orElseGet(List::of);
    }
}
