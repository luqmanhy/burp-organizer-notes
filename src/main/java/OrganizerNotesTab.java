
import burp.api.montoya.logging.Logging;
import models.Category;
import models.ExtensionSettings;
import models.Notes;
import services.HotKeyText;
import services.NotesJsonService;
import services.SafeTextCellRenderer;
import services.TimestampCellRenderer;
import storages.CategoryStorage;
import storages.NotesStorage;
import storages.SettingsStorage;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;

public class OrganizerNotesTab {
    private final Logging logging;
    private final Frame parentFrame;
    private final JPanel panel;
    private final DefaultTableModel tableModel;
    private final JTable notesTable;
    private final JTextField searchField;
    private final JLabel hotkeyHintLabel;
    private final TableRowSorter<DefaultTableModel> tableSorter;
    private final NotesStorage notesStorage;
    private final CategoryStorage categoryStorage;
    private final SettingsStorage settingsStorage;
    private final NotesJsonService notesJsonService;
    private final List<SwingWorker<?, ?>> activeWorkers;

    public OrganizerNotesTab(Logging logging, Frame parentFrame, NotesStorage notesStorage,
                             CategoryStorage categoryStorage, SettingsStorage settingsStorage) {
        this.logging = logging;
        this.parentFrame = parentFrame;

        this.notesStorage = notesStorage;
        this.categoryStorage = categoryStorage;
        this.settingsStorage = settingsStorage;
        this.notesJsonService = new NotesJsonService();
        this.activeWorkers = new CopyOnWriteArrayList<>();

        panel = new JPanel(new BorderLayout());

        tableModel = new DefaultTableModel(new Object[]{"No.", "Notes", "Category", "Updated"}, 0);
        notesTable = new JTable(tableModel) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        notesTable.setDefaultRenderer(Object.class, new SafeTextCellRenderer());
        notesTable.getColumnModel().getColumn(3).setCellRenderer(new TimestampCellRenderer());
        tableSorter = new TableRowSorter<>(tableModel);
        notesTable.setRowSorter(tableSorter);

        TableColumn column = notesTable.getColumnModel().getColumn(0);
        column.setPreferredWidth(50);
        column.setMaxWidth(50);
        column.setMinWidth(50);

        TableColumn updatedColumn = notesTable.getColumnModel().getColumn(3);
        updatedColumn.setPreferredWidth(130);
        updatedColumn.setMaxWidth(160);

        searchField = new JTextField();
        searchField.setToolTipText("Filter by note text or category");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });

        refreshNotesTable();

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton manageCategoryButton = new JButton("Manage Categories");
        manageCategoryButton.addActionListener(e -> new CategoryManagerDialog(parentFrame, this, categoryStorage, notesStorage));


        JButton addButton = new JButton("Add Note");
        addButton.addActionListener(this::addNotes);

        JButton editButton = new JButton("Edit Note");
        editButton.addActionListener(this::editNotes);

        JButton deleteButton = new JButton("Delete Notes");
        deleteButton.addActionListener(this::deleteNotes);

        JButton importButton = new JButton("Import JSON");
        importButton.addActionListener(this::importNotes);

        JButton exportButton = new JButton("Export JSON");
        exportButton.addActionListener(this::exportNotes);

        buttonPanel.add(Box.createVerticalStrut(20));
        buttonPanel.add(manageCategoryButton);
        buttonPanel.add(Box.createVerticalStrut(40));

        buttonPanel.add(addButton);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(editButton);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(deleteButton);

        JPanel bottomButtonPanel = new JPanel();
        bottomButtonPanel.setLayout(new BoxLayout(bottomButtonPanel, BoxLayout.Y_AXIS));

        bottomButtonPanel.setBorder(BorderFactory.createEmptyBorder(50, 10, 10, 10));
        bottomButtonPanel.add(importButton);
        bottomButtonPanel.add(Box.createVerticalStrut(10));
        bottomButtonPanel.add(exportButton);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(buttonPanel, BorderLayout.NORTH);
        leftPanel.add(bottomButtonPanel, BorderLayout.SOUTH);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.2;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.anchor = GridBagConstraints.SOUTHWEST;
        mainPanel.add(leftPanel, gbc);

        hotkeyHintLabel = new JLabel();
        hotkeyHintLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        updateHotkeyHint(settingsStorage.getSettings().hotkey());

        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        searchPanel.add(new JLabel("Search:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(hotkeyHintLabel, BorderLayout.SOUTH);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(notesTable), BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        gbc.fill = GridBagConstraints.BOTH;
        mainPanel.add(tablePanel, gbc);

        panel.add(mainPanel, BorderLayout.CENTER);
    }

    public JPanel getPanel() {
        return panel;
    }

    public void applySettings(ExtensionSettings settings) {
        updateHotkeyHint(settings.hotkey());
    }

    private void updateHotkeyHint(String hotKey) {
        String display = HotKeyText.display(hotKey);
        hotkeyHintLabel.setText("Hotkey: " + display + " opens the note picker in the HTTP message editor.");
        hotkeyHintLabel.setToolTipText((HotKeyText.isMac() ? "Option is the Alt key on macOS. " : "")
                + "Select a request in Repeater or the Proxy message editor, press "
                + display + ", then choose a note to send to Organizer.");
    }

    public void cancelActiveWorkers() {
        for (SwingWorker<?, ?> worker : activeWorkers) {
            worker.cancel(true);
        }
        activeWorkers.clear();
    }

    private void startWorker(SwingWorker<?, ?> worker) {
        activeWorkers.add(worker);
        worker.execute();
    }

    private void applyFilter() {
        String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            tableSorter.setRowFilter(null);
            return;
        }

        tableSorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(RowFilter.Entry<? extends DefaultTableModel, ? extends Integer> entry) {
                String noteText = entry.getStringValue(1).toLowerCase(Locale.ROOT);
                String category = entry.getStringValue(2).toLowerCase(Locale.ROOT);
                return noteText.contains(query) || category.contains(query);
            }
        });
    }


    private void deleteNotes(ActionEvent e) {
        int[] selectedRows = notesTable.getSelectedRows();
        if (selectedRows.length > 0) {
            String deleteMessage = "Delete " + selectedRows.length
                    + (selectedRows.length == 1 ? " selected note?" : " selected notes?");
            boolean confirmed = !settingsStorage.getSettings().confirmDelete()
                    || JOptionPane.showConfirmDialog(parentFrame, deleteMessage, "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;

            if (confirmed) {
                int[] modelRows = Arrays.stream(selectedRows)
                        .map(notesTable::convertRowIndexToModel)
                        .sorted()
                        .toArray();

                for (int i = modelRows.length - 1; i >= 0; i--) {
                    notesStorage.deleteNote(modelRows[i]);
                }
                refreshNotesTable();
            }
        } else {
            JOptionPane.showMessageDialog(parentFrame, "Select at least one note to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }


    private void addNotes(ActionEvent e) {
        List<Category> categories = categoryStorage.getCategories();
        JComboBox<String> categoryComboBox = new JComboBox<>();
        categoryComboBox.addItem(NotesStorage.SELECT_CATEGORY_PLACEHOLDER);
        for (Category cat : categories) {
            categoryComboBox.addItem(cat.category());
        }

        String defaultCategory = settingsStorage.getSettings().defaultCategory();
        if (!defaultCategory.isEmpty()) {
            categoryComboBox.setSelectedItem(defaultCategory);
        }

        JTextArea textArea = new JTextArea(7, 50);
        JScrollPane scrollPane = new JScrollPane(textArea);

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel notesLabel = new JLabel("Note:");
        notesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);


        inputPanel.add(categoryLabel);
        inputPanel.add(categoryComboBox);
        inputPanel.add(Box.createVerticalStrut(10));
        inputPanel.add(notesLabel);
        inputPanel.add(scrollPane);

        int result = JOptionPane.showConfirmDialog(parentFrame, inputPanel, "Add Note",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        String note = textArea.getText().trim();
        String selectedCategory = (String) categoryComboBox.getSelectedItem();

        if (result == JOptionPane.OK_OPTION) {
            if (note.isEmpty()) {
                JOptionPane.showMessageDialog(parentFrame, "Note cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Notes newNote = new Notes(note, new Category(selectedCategory));
            if (notesStorage.getNotes().contains(newNote)) {
                JOptionPane.showMessageDialog(parentFrame, "Note already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                notesStorage.addNote(newNote);
                refreshNotesTable();
            }
        }
    }

    private void editNotes(ActionEvent e) {
        int[] selectedRows = notesTable.getSelectedRows();
        if (selectedRows.length > 1) {
            JOptionPane.showMessageDialog(parentFrame,
                    "You can only edit one note at a time!",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int selectedRow = notesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(parentFrame, "Select a note to edit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = notesTable.convertRowIndexToModel(selectedRow);
        Notes oldNote = notesStorage.getNotes().get(modelRow);

        JTextArea textArea = new JTextArea(6, 50);
        textArea.setText(oldNote.notes());
        JScrollPane scrollPane = new JScrollPane(textArea);

        List<Category> categories = categoryStorage.getCategories();
        JComboBox<String> categoryComboBox = new JComboBox<>();
        categoryComboBox.addItem(NotesStorage.SELECT_CATEGORY_PLACEHOLDER);
        for (Category cat : categories) {
            categoryComboBox.addItem(cat.category());
        }
        categoryComboBox.setSelectedItem(oldNote.category().category());

        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        categoryComboBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel notesLabel = new JLabel("Note:");
        notesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);


        inputPanel.add(categoryLabel);
        inputPanel.add(categoryComboBox);
        inputPanel.add(Box.createVerticalStrut(10));
        inputPanel.add(notesLabel);
        inputPanel.add(scrollPane);

        int result = JOptionPane.showConfirmDialog(parentFrame, inputPanel, "Edit Note",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        String newContent = textArea.getText().trim();
        String newCategory = (String) categoryComboBox.getSelectedItem();

        if (result == JOptionPane.OK_OPTION && !newContent.isEmpty()) {
            if (notesStorage.hasNoteText(newContent, modelRow)) {
                JOptionPane.showMessageDialog(parentFrame, "Note already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Notes updatedNote = oldNote.withContent(newContent, new Category(newCategory));
            notesStorage.updateNote(modelRow, updatedNote);
            refreshNotesTable();
        } else if (result == JOptionPane.OK_OPTION) {
            JOptionPane.showMessageDialog(parentFrame, "Note cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshNotesTable() {
        tableModel.setRowCount(0);
        List<Notes> notes = notesStorage.getNotes();
        for (int i = 0; i < notes.size(); i++) {
            Notes note = notes.get(i);
            tableModel.addRow(new Object[]{i + 1, note.notes(), note.category().category(), note.updatedAt()});
        }
    }


    private void exportNotes(ActionEvent e) {
        List<Notes> notes = List.copyOf(notesStorage.getNotes());
        if (notes.isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "There are no notes to export.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("JSON files", "json"));
        int returnValue = fileChooser.showSaveDialog(parentFrame);
        if (returnValue != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        File file = selectedFile.getName().toLowerCase().endsWith(".json")
                ? selectedFile
                : new File(selectedFile.getAbsolutePath() + ".json");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                String json = notesJsonService.toJson(notes);
                Files.writeString(file.toPath(), json, StandardCharsets.UTF_8);
                return null;
            }

            @Override
            protected void done() {
                activeWorkers.remove(this);
                try {
                    get();
                    JOptionPane.showMessageDialog(parentFrame, "Notes exported to: " + file.getAbsolutePath());
                } catch (CancellationException ex) {
                    logging.logToError("Notes export cancelled", ex);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    logging.logToError("Notes export interrupted", ex);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    logging.logToError("Failed to export notes", cause);
                    JOptionPane.showMessageDialog(parentFrame,
                            "Error exporting notes: " + describe(cause),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        startWorker(worker);
    }

    private void importNotes(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("JSON files", "json"));
        int returnValue = fileChooser.showOpenDialog(parentFrame);

        if (returnValue != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = fileChooser.getSelectedFile();

        SwingWorker<List<Notes>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Notes> doInBackground() throws Exception {
                String content = Files.readString(file.toPath(), StandardCharsets.UTF_8).trim();
                return notesJsonService.fromJson(content);
            }

            @Override
            protected void done() {
                activeWorkers.remove(this);
                try {
                    List<Notes> importedNotes = get();
                    notesStorage.addNotes(importedNotes);
                    categoryStorage.addCategories(importedNotes.stream()
                            .map(Notes::category)
                            .filter(category -> !category.category().equals(NotesStorage.SELECT_CATEGORY_PLACEHOLDER))
                            .toList());

                    refreshNotesTable();
                    JOptionPane.showMessageDialog(parentFrame, "Notes imported successfully.");
                } catch (CancellationException ex) {
                    logging.logToError("Notes import cancelled", ex);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    logging.logToError("Notes import interrupted", ex);
                } catch (ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    logging.logToError("Failed to import notes", cause);
                    JOptionPane.showMessageDialog(parentFrame,
                            "Error importing notes: " + describe(cause),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        startWorker(worker);
    }

    private String describe(Throwable cause) {
        String message = cause.getMessage();
        return message == null || message.isBlank() ? cause.getClass().getSimpleName() : message;
    }

}
