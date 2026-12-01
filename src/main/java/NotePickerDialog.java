import models.Notes;
import services.DisplayText;
import storages.NotesStorage;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class NotePickerDialog extends JDialog {
    private static final int PREVIEW_LENGTH = 160;

    private final NotesStorage notesStorage;
    private final List<Notes> allNotes;
    private final DefaultListModel<Notes> listModel;
    private final JList<Notes> notesList;
    private final JTextField searchField;
    private final JButton pinButton;
    private Notes selectedNote;

    public NotePickerDialog(Frame parent, List<Notes> notes, NotesStorage notesStorage) {
        super(parent, "Send Request to Organizer", true);
        this.notesStorage = notesStorage;

        allNotes = new ArrayList<>(notes);
        sortNotes(allNotes);

        listModel = new DefaultListModel<>();
        notesList = new JList<>(listModel);
        notesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        notesList.setCellRenderer(new NoteRenderer());
        notesList.addListSelectionListener(e -> updatePinButton());

        searchField = new JTextField();
        searchField.setToolTipText("Filter by note text or category");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshList(null);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshList(null);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshList(null);
            }
        });

        JLabel hintLabel = new JLabel("Pinned (\u2605) and recently used notes appear first.");
        hintLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        searchPanel.add(new JLabel("Search:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(hintLabel, BorderLayout.SOUTH);

        pinButton = new JButton("Pin");
        pinButton.addActionListener(e -> togglePinned());

        JButton sendButton = new JButton("Send");
        sendButton.addActionListener(e -> confirmSelection());

        JButton cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(pinButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(cancelButton);

        notesList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    confirmSelection();
                }
            }
        });

        notesList.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "confirmSelection");
        notesList.getActionMap().put("confirmSelection", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmSelection();
            }
        });

        getRootPane().setDefaultButton(sendButton);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closeDialog");
        getRootPane().getActionMap().put("closeDialog", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        setLayout(new BorderLayout());
        add(searchPanel, BorderLayout.NORTH);
        add(new JScrollPane(notesList), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshList(null);
        setSize(560, 440);
        setLocationRelativeTo(parent);
    }

    public Notes showDialog() {
        SwingUtilities.invokeLater(searchField::requestFocusInWindow);
        setVisible(true);
        return selectedNote;
    }

    private void sortNotes(List<Notes> notes) {
        Comparator<Notes> pinnedFirst = Comparator.comparing(Notes::pinned).reversed();
        Comparator<Notes> recentFirst = Comparator.comparingLong(Notes::lastUsedAt).reversed();
        notes.sort(pinnedFirst
                .thenComparing(recentFirst)
                .thenComparing(note -> note.category().category(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Notes::notes, String.CASE_INSENSITIVE_ORDER));
    }

    private void refreshList(String preferredNoteId) {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        listModel.clear();
        int preferredIndex = -1;

        for (Notes note : allNotes) {
            if (query.isEmpty() || matches(note, query)) {
                listModel.addElement(note);
                if (preferredNoteId != null && note.id().equals(preferredNoteId)) {
                    preferredIndex = listModel.size() - 1;
                }
            }
        }

        if (preferredIndex >= 0) {
            notesList.setSelectedIndex(preferredIndex);
        } else if (!listModel.isEmpty()) {
            notesList.setSelectedIndex(0);
        }

        updatePinButton();
    }

    private boolean matches(Notes note, String query) {
        return note.notes().toLowerCase(Locale.ROOT).contains(query)
                || note.category().category().toLowerCase(Locale.ROOT).contains(query);
    }

    private void togglePinned() {
        Notes note = notesList.getSelectedValue();
        if (note == null) {
            return;
        }

        notesStorage.setPinned(note.id(), !note.pinned());
        allNotes.clear();
        allNotes.addAll(notesStorage.getNotes());
        sortNotes(allNotes);
        refreshList(note.id());
    }

    private void updatePinButton() {
        Notes note = notesList.getSelectedValue();
        pinButton.setEnabled(note != null);
        pinButton.setText(note != null && note.pinned() ? "Unpin" : "Pin");
    }

    private void confirmSelection() {
        Notes note = notesList.getSelectedValue();
        if (note == null) {
            return;
        }

        selectedNote = note;
        dispose();
    }

    private static final class NoteRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                                                      boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

            Notes note = (Notes) value;
            String category = note.category().category();
            String prefix = category.isEmpty() ? "" : "[" + category + "] ";
            String pinned = note.pinned() ? "\u2605 " : "";
            setText(DisplayText.toMenuItemText(pinned + prefix + note.notes(), PREVIEW_LENGTH));
            return this;
        }
    }
}
