package models;

import java.util.Objects;

public record Notes(String notes, Category category) {
    public Notes {
        notes = notes == null ? "" : notes;
        category = category == null ? new Category("") : category;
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
