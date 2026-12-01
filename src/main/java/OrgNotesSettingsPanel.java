import burp.api.montoya.ui.settings.SettingsPanel;
import models.Category;
import models.ExtensionSettings;
import services.HotKeyText;
import storages.CategoryStorage;
import storages.SettingsStorage;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class OrgNotesSettingsPanel implements SettingsPanel {
    private static final String UNCATEGORIZED_LABEL = "(Uncategorized)";

    private final Frame parentFrame;
    private final SettingsStorage settingsStorage;
    private final CategoryStorage categoryStorage;
    private final Consumer<ExtensionSettings> onApply;

    private final JPanel panel;
    private final JTextField hotkeyField;
    private final JComboBox<String> defaultCategoryCombo;
    private final JCheckBox confirmDeleteCheck;
    private final JSpinner previewLengthSpinner;
    private final JCheckBox autoBackupCheck;
    private final JTextField backupPathField;
    private final JButton browseButton;
    private final JLabel statusLabel;

    public OrgNotesSettingsPanel(Frame parentFrame, SettingsStorage settingsStorage,
                                 CategoryStorage categoryStorage, Consumer<ExtensionSettings> onApply) {
        this.parentFrame = parentFrame;
        this.settingsStorage = settingsStorage;
        this.categoryStorage = categoryStorage;
        this.onApply = onApply;

        ExtensionSettings settings = settingsStorage.getSettings();

        hotkeyField = new JTextField(settings.hotkey(), 20);
        defaultCategoryCombo = new JComboBox<>();
        confirmDeleteCheck = new JCheckBox("Ask for confirmation before deleting notes", settings.confirmDelete());
        previewLengthSpinner = new JSpinner(new SpinnerNumberModel(
                settings.menuPreviewLength(), 20, 500, 10));
        autoBackupCheck = new JCheckBox("Automatically back up notes to a JSON file", settings.autoBackupEnabled());
        backupPathField = new JTextField(settings.autoBackupPath(), 30);
        browseButton = new JButton("Browse...");
        browseButton.addActionListener(e -> chooseBackupPath());
        autoBackupCheck.addActionListener(e -> updateBackupControls());
        statusLabel = new JLabel(" ");

        refreshCategories();
        defaultCategoryCombo.setSelectedItem(settings.defaultCategory().isEmpty()
                ? UNCATEGORIZED_LABEL
                : settings.defaultCategory());

        panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(gbc, row++, "Hotkey", hotkeyField);

        JLabel hotkeyHint = new JLabel(
                "Use Ctrl/Alt/Shift + key. On macOS Burp maps Ctrl to Cmd and Alt to Option.");
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 1;
        panel.add(hotkeyHint, gbc);

        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        categoryPanel.add(defaultCategoryCombo);
        JButton refreshCategoriesButton = new JButton("Refresh");
        refreshCategoriesButton.addActionListener(e -> refreshCategories());
        categoryPanel.add(Box.createHorizontalStrut(5));
        categoryPanel.add(refreshCategoriesButton);
        addRow(gbc, row++, "Default category", categoryPanel);

        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 1;
        panel.add(confirmDeleteCheck, gbc);

        addRow(gbc, row++, "Context menu preview length", previewLengthSpinner);

        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 1;
        panel.add(autoBackupCheck, gbc);

        JPanel backupPanel = new JPanel(new BorderLayout(5, 0));
        backupPanel.add(backupPathField, BorderLayout.CENTER);
        backupPanel.add(browseButton, BorderLayout.EAST);
        addRow(gbc, row++, "Backup file", backupPanel);

        JButton applyButton = new JButton("Apply");
        applyButton.addActionListener(e -> applySettings());
        JPanel applyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        applyPanel.add(applyButton);
        applyPanel.add(Box.createHorizontalStrut(10));
        applyPanel.add(statusLabel);

        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.weightx = 1;
        panel.add(applyPanel, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(Box.createVerticalGlue(), gbc);

        updateBackupControls();
    }

    @Override
    public JComponent uiComponent() {
        return panel;
    }

    @Override
    public Set<String> keywords() {
        return Set.of("organizer", "notes", "orgnotes", "hotkey", "backup", "category");
    }

    private void addRow(GridBagConstraints gbc, int row, String label, JComponent component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(component, gbc);
    }

    private void refreshCategories() {
        String selected = (String) defaultCategoryCombo.getSelectedItem();
        defaultCategoryCombo.removeAllItems();
        defaultCategoryCombo.addItem(UNCATEGORIZED_LABEL);

        List<Category> categories = categoryStorage.getCategories();
        for (Category category : categories) {
            defaultCategoryCombo.addItem(category.category());
        }

        if (selected != null) {
            defaultCategoryCombo.setSelectedItem(selected);
        }
    }

    private void chooseBackupPath() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("JSON files", "json"));
        fileChooser.setSelectedFile(new File(backupPathField.getText()));

        if (fileChooser.showSaveDialog(parentFrame) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        File file = selectedFile.getName().toLowerCase().endsWith(".json")
                ? selectedFile
                : new File(selectedFile.getAbsolutePath() + ".json");
        backupPathField.setText(file.getAbsolutePath());
    }

    private void updateBackupControls() {
        boolean enabled = autoBackupCheck.isSelected();
        backupPathField.setEnabled(enabled);
        browseButton.setEnabled(enabled);
    }

    private void applySettings() {
        String selectedCategory = (String) defaultCategoryCombo.getSelectedItem();
        String defaultCategory = selectedCategory == null || selectedCategory.equals(UNCATEGORIZED_LABEL)
                ? ""
                : selectedCategory;

        ExtensionSettings settings = new ExtensionSettings(
                hotkeyField.getText(),
                defaultCategory,
                confirmDeleteCheck.isSelected(),
                (Integer) previewLengthSpinner.getValue(),
                autoBackupCheck.isSelected(),
                backupPathField.getText()
        );

        hotkeyField.setText(settings.hotkey());
        backupPathField.setText(settings.autoBackupPath());
        settingsStorage.save(settings);
        onApply.accept(settings);
        statusLabel.setText("Settings saved. Hotkey: " + HotKeyText.display(settings.hotkey()));
    }
}
