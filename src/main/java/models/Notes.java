package models;

import java.util.Objects;
import java.util.UUID;

public record Notes(String id, String notes, Category category, long createdAt, long updatedAt,
                    long lastUsedAt, int useCount, boolean pinned) {
    public Notes(String notes, Category category) {
        this(null, notes, category, 0L, 0L, 0L, 0, false);
    }

    public Notes(String id, String notes, Category category, long createdAt, long updatedAt) {
        this(id, notes, category, createdAt, updatedAt, 0L, 0, false);
    }

    public Notes {
        long now = System.currentTimeMillis();
        id = id == null || id.isBlank() ? UUID.randomUUID().toString() : id;
        notes = notes == null ? "" : notes;
        category = category == null ? new Category("") : category;
        createdAt = createdAt <= 0 ? now : createdAt;
        updatedAt = updatedAt <= 0 ? createdAt : updatedAt;
        lastUsedAt = Math.max(0L, lastUsedAt);
        useCount = Math.max(0, useCount);
    }

    public Notes withContent(String newNotes, Category newCategory) {
        return new Notes(id, newNotes, newCategory, createdAt, System.currentTimeMillis(),
                lastUsedAt, useCount, pinned);
    }

    public Notes markUsed() {
        return new Notes(id, notes, category, createdAt, updatedAt,
                System.currentTimeMillis(), useCount + 1, pinned);
    }

    public Notes withPinned(boolean pinned) {
        return new Notes(id, notes, category, createdAt, updatedAt, lastUsedAt, useCount, pinned);
    }

    @Override
    public String toString() {
        return notes;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Notes notes = (Notes) obj;
        return Objects.equals(this.notes, notes.notes);
    }

    @Override
    public int hashCode() {
        return Objects.hash(notes);
    }
}
