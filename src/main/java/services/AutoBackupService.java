package services;

import burp.api.montoya.logging.Logging;
import models.ExtensionSettings;
import models.Notes;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

public final class AutoBackupService {
    private final Logging logging;
    private final NotesJsonService notesJsonService;
    private final ExecutorService executor;

    public AutoBackupService(Logging logging) {
        this.logging = logging;
        this.notesJsonService = new NotesJsonService();
        this.executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "organizer-notes-backup");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void backup(List<Notes> notes, ExtensionSettings settings) {
        if (settings == null || !settings.autoBackupEnabled()) {
            return;
        }

        List<Notes> snapshot = List.copyOf(notes);
        String backupPath = settings.autoBackupPath();

        try {
            executor.submit(() -> writeBackup(snapshot, backupPath));
        } catch (RejectedExecutionException e) {
            logging.logToError("Auto-backup rejected", e);
        }
    }

    public void shutdown() {
        executor.shutdownNow();
    }

    private void writeBackup(List<Notes> notes, String backupPath) {
        try {
            Path target = Path.of(backupPath).toAbsolutePath();
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            Path tempFile = Files.createTempFile(parent, "organizer-notes-backup-", ".tmp");
            Files.writeString(tempFile, notesJsonService.toJson(notes), StandardCharsets.UTF_8);
            Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            logging.logToError("Failed to write auto-backup to " + backupPath, e);
        }
    }
}
