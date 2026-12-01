package services;

import burp.api.montoya.logging.Logging;
import models.Category;
import models.ExtensionSettings;
import models.Notes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class AutoBackupServiceTest {
    @TempDir
    Path tempDir;

    @Test
    void writesBackupFileWhenEnabled() throws Exception {
        Path backupFile = tempDir.resolve("backup.json");
        ExtensionSettings settings = new ExtensionSettings(
                "Ctrl+Alt+O", "", true, 100, true, backupFile.toString());
        AutoBackupService service = new AutoBackupService(mock(Logging.class));

        try {
            service.backup(List.of(new Notes("hello", new Category("API"))), settings);

            long deadline = System.currentTimeMillis() + 2_000;
            while (!Files.exists(backupFile) && System.currentTimeMillis() < deadline) {
                Thread.sleep(20);
            }

            assertTrue(Files.exists(backupFile));
            String content = Files.readString(backupFile, StandardCharsets.UTF_8);
            assertTrue(content.contains("hello"));
        } finally {
            service.shutdown();
        }
    }
}
