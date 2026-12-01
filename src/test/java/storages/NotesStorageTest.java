package storages;

import burp.api.montoya.persistence.Persistence;
import burp.api.montoya.persistence.Preferences;
import models.Category;
import models.Notes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotesStorageTest {
    private static final String STORAGE_KEY = "notes_db";

    private Preferences preferences;
    private Persistence persistence;

    @BeforeEach
    void setUp() {
        preferences = mock(Preferences.class);
        persistence = mock(Persistence.class);
        when(persistence.preferences()).thenReturn(preferences);
    }

    @Test
    void returnsEmptyListWhenNoDataIsStored() {
        NotesStorage storage = new NotesStorage(persistence);

        assertTrue(storage.getNotes().isEmpty());
    }

    @Test
    void loadsPersistedNotes() {
        when(preferences.getString(STORAGE_KEY)).thenReturn(
                "[{\"notes\":\"hello\",\"category\":{\"category\":\"API\"}}]");

        NotesStorage storage = new NotesStorage(persistence);

        assertEquals(1, storage.getNotes().size());
        assertEquals("hello", storage.getNotes().get(0).notes());
        assertEquals("API", storage.getNotes().get(0).category().category());
    }

    @Test
    void migratesLegacyNotesOnLoad() {
        when(preferences.getString(STORAGE_KEY)).thenReturn(
                "[{\"notes\":\"hello\",\"category\":{\"category\":\"API\"}}]");

        new NotesStorage(persistence);

        verify(preferences).setString(eq(STORAGE_KEY), contains("\"id\""));
    }

    @Test
    void returnsEmptyListWhenStoredJsonIsNullLiteral() {
        when(preferences.getString(STORAGE_KEY)).thenReturn("null");

        NotesStorage storage = new NotesStorage(persistence);

        assertTrue(storage.getNotes().isEmpty());
    }

    @Test
    void returnsEmptyListWhenStoredJsonIsMalformed() {
        when(preferences.getString(STORAGE_KEY)).thenReturn("{");

        NotesStorage storage = new NotesStorage(persistence);

        assertTrue(storage.getNotes().isEmpty());
    }

    @Test
    void addsNoteAndPersistsIt() {
        NotesStorage storage = new NotesStorage(persistence);

        storage.addNote(new Notes("hello", new Category("API")));

        assertEquals(1, storage.getNotes().size());
        verify(preferences).setString(eq(STORAGE_KEY), contains("hello"));
    }

    @Test
    void ignoresDuplicateNoteText() {
        NotesStorage storage = new NotesStorage(persistence);

        storage.addNote(new Notes("hello", new Category("API")));
        storage.addNote(new Notes("hello", new Category("Web")));

        assertEquals(1, storage.getNotes().size());
        verify(preferences, times(1)).setString(eq(STORAGE_KEY), contains("hello"));
    }

    @Test
    void addsMultipleNotesWithSingleSave() {
        NotesStorage storage = new NotesStorage(persistence);

        storage.addNotes(java.util.List.of(
                new Notes("first", new Category("API")),
                new Notes("second", new Category("Web")),
                new Notes("first", new Category("Other"))
        ));

        assertEquals(2, storage.getNotes().size());
        verify(preferences, times(1)).setString(eq(STORAGE_KEY), contains("second"));
    }

    @Test
    void detectsDuplicateNoteTextIgnoringOneIndex() {
        NotesStorage storage = new NotesStorage(persistence);
        storage.addNote(new Notes("first", new Category("API")));
        storage.addNote(new Notes("second", new Category("API")));

        assertTrue(storage.hasNoteText("first", 1));
        assertFalse(storage.hasNoteText("first", 0));
        assertFalse(storage.hasNoteText("missing", -1));
    }

    @Test
    void updateNotePreservesIdAndCreationTime() {
        NotesStorage storage = new NotesStorage(persistence);
        storage.addNote(new Notes("first", new Category("API")));
        Notes original = storage.getNotes().get(0);

        storage.updateNote(0, new Notes("updated", new Category("Web")));
        Notes updated = storage.getNotes().get(0);

        assertEquals(original.id(), updated.id());
        assertEquals(original.createdAt(), updated.createdAt());
        assertEquals("updated", updated.notes());
        assertEquals("Web", updated.category().category());
        assertEquals(original.useCount(), updated.useCount());
        assertEquals(original.pinned(), updated.pinned());
    }

    @Test
    void marksNoteUsedById() {
        NotesStorage storage = new NotesStorage(persistence);
        storage.addNote(new Notes("first", new Category("API")));
        Notes original = storage.getNotes().get(0);

        storage.markUsed(original.id());
        Notes used = storage.getNotes().get(0);

        assertEquals(1, used.useCount());
        assertTrue(used.lastUsedAt() > 0);
    }

    @Test
    void pinsNoteById() {
        NotesStorage storage = new NotesStorage(persistence);
        storage.addNote(new Notes("first", new Category("API")));
        Notes original = storage.getNotes().get(0);

        storage.setPinned(original.id(), true);
        assertTrue(storage.getNotes().get(0).pinned());

        storage.setPinned(original.id(), false);
        assertFalse(storage.getNotes().get(0).pinned());
    }

    @Test
    void callsSaveListenerAfterChanges() {
        NotesStorage storage = new NotesStorage(persistence);
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        storage.setOnSaveListener(calls::incrementAndGet);

        storage.addNote(new Notes("first", new Category("API")));

        assertEquals(1, calls.get());
    }

    @Test
    void convertsPlaceholderCategoryToUncategorized() {
        NotesStorage storage = new NotesStorage(persistence);

        storage.addNote(new Notes("hello", new Category("-- Select Category --")));

        assertEquals(1, storage.getNotesUncategorized().size());
        assertTrue(storage.getNotesByCategory("-- Select Category --").isEmpty());
    }

    @Test
    void deletesNoteByIndex() {
        NotesStorage storage = new NotesStorage(persistence);
        storage.addNote(new Notes("first", new Category("API")));
        storage.addNote(new Notes("second", new Category("API")));

        storage.deleteNote(0);

        assertEquals(1, storage.getNotes().size());
        assertEquals("second", storage.getNotes().get(0).notes());
    }

    @Test
    void updatesCategoryForMatchingNotes() {
        NotesStorage storage = new NotesStorage(persistence);
        storage.addNote(new Notes("first", new Category("API")));
        storage.addNote(new Notes("second", new Category("API")));

        storage.updateNotesCategory("API", "Web");

        assertEquals(2, storage.getNotesByCategory("Web").size());
        assertTrue(storage.getNotesByCategory("API").isEmpty());
    }

    @Test
    void doesNotPersistInvalidUpdates() {
        NotesStorage storage = new NotesStorage(persistence);
        storage.addNote(new Notes("first", new Category("API")));

        storage.updateNote(0, new Notes("", new Category("API")));

        assertEquals("first", storage.getNotes().get(0).notes());
        verify(preferences, times(1)).setString(eq(STORAGE_KEY), contains("first"));
        verify(preferences, never()).setString(eq(STORAGE_KEY), contains("\"\""));
    }
}
