package storages;

import burp.api.montoya.persistence.Persistence;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import models.Category;
import models.Notes;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class NotesStorage {
    public static final String SELECT_CATEGORY_PLACEHOLDER = "-- Select Category --";

    private static final String STORAGE_KEY = "notes_db";
    private final Persistence persistence;
    private final List<Notes> notes;
    private Runnable onSaveListener = () -> { };

    public NotesStorage(Persistence persistence) {
        this.persistence = persistence;
        this.notes = loadNotes();
        if (!notes.isEmpty()) {
            saveNotes();
        }
    }

    public List<Notes> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public void setOnSaveListener(Runnable onSaveListener) {
        this.onSaveListener = onSaveListener == null ? () -> { } : onSaveListener;
    }

    public void markUsed(String noteId) {
        for (int i = 0; i < notes.size(); i++) {
            Notes note = notes.get(i);
            if (note.id().equals(noteId)) {
                notes.set(i, note.markUsed());
                saveNotes();
                return;
            }
        }
    }

    public void setPinned(String noteId, boolean pinned) {
        for (int i = 0; i < notes.size(); i++) {
            Notes note = notes.get(i);
            if (note.id().equals(noteId)) {
                notes.set(i, note.withPinned(pinned));
                saveNotes();
                return;
            }
        }
    }

    public List<Notes> getNotesByCategory(String category) {
        return notes.stream()
                .filter(note -> note.category().category().equals(category))
                .collect(Collectors.toList());
    }

    public List<Notes> getNotesUncategorized() {
        return notes.stream()
                .filter(note -> note.category().category().isEmpty())
                .collect(Collectors.toList());
    }

    public boolean hasNoteText(String noteText, int ignoredIndex) {
        for (int i = 0; i < notes.size(); i++) {
            if (i != ignoredIndex && notes.get(i).notes().equals(noteText)) {
                return true;
            }
        }
        return false;
    }

    public void addNote(Notes note) {
        if (note == null || notes.contains(note) || note.notes().isEmpty()) {
            return;
        }

        notes.add(normalizePlaceholderCategory(ensureUniqueId(note)));
        saveNotes();
    }

    public void addNotes(List<Notes> newNotes) {
        boolean changed = false;

        for (Notes note : newNotes) {
            if (note == null || note.notes().isEmpty() || notes.contains(note)) {
                continue;
            }

            notes.add(normalizePlaceholderCategory(ensureUniqueId(note)));
            changed = true;
        }

        if (changed) {
            saveNotes();
        }
    }

    public void deleteNote(int index) {
        if (index >= 0 && index < notes.size()) {
            notes.remove(index);
            saveNotes();
        }
    }

    public void updateNote(int index, Notes newNote) {
        if (index < 0 || index >= notes.size() || newNote == null || newNote.notes().isEmpty()) {
            return;
        }

        Notes normalizedNote = normalizePlaceholderCategory(newNote);
        Notes existingNote = notes.get(index);
        Notes updatedNote = new Notes(
                existingNote.id(),
                normalizedNote.notes(),
                normalizedNote.category(),
                existingNote.createdAt(),
                System.currentTimeMillis(),
                existingNote.lastUsedAt(),
                existingNote.useCount(),
                existingNote.pinned()
        );

        notes.set(index, updatedNote);
        saveNotes();
    }

    private Notes ensureUniqueId(Notes note) {
        boolean idExists = notes.stream().anyMatch(existing -> existing.id().equals(note.id()));
        if (!idExists) {
            return note;
        }
        return new Notes(null, note.notes(), note.category(), note.createdAt(), note.updatedAt(),
                note.lastUsedAt(), note.useCount(), note.pinned());
    }

    private Notes normalizePlaceholderCategory(Notes note) {
        if (note.category().category().equals(SELECT_CATEGORY_PLACEHOLDER)) {
            return new Notes(note.id(), note.notes(), new Category(""), note.createdAt(), note.updatedAt(),
                    note.lastUsedAt(), note.useCount(), note.pinned());
        }
        return note;
    }

    private void saveNotes() {
        Gson gson = new Gson();
        String json = gson.toJson(notes);

        persistence.preferences().setString(STORAGE_KEY, json);
        onSaveListener.run();
    }

    private List<Notes> loadNotes() {
        String savedData = persistence.preferences().getString(STORAGE_KEY);

        if (savedData == null || savedData.isEmpty()) {
            return new ArrayList<>();
        }

        Gson gson = new Gson();
        Type categoryListType = new TypeToken<List<Notes>>() {}.getType();
        try {
            List<Notes> loadedNotes = gson.fromJson(savedData, categoryListType);
            if (loadedNotes == null) {
                return new ArrayList<>();
            }
            loadedNotes.removeIf(Objects::isNull);
            return new ArrayList<>(loadedNotes);
        } catch (JsonSyntaxException e) {
            return new ArrayList<>();
        }
    }

    public void updateNotesCategory(String oldCategory, String newCategory) {
        boolean changed = false;

        for (int i = 0; i < notes.size(); i++) {
            Notes note = notes.get(i);
            if (note.category().category().equals(oldCategory)) {
                notes.set(i, note.withContent(note.notes(), new Category(newCategory)));
                changed = true;
            }
        }

        if (changed) {
            saveNotes();
        }
    }
}
