package models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotesTest {
    @Test
    void equalsAndHashCodeAreConsistentForSameText() {
        Notes first = new Notes("same note", new Category("API"));
        Notes second = new Notes("same note", new Category("Web"));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void differentTextProducesDifferentHash() {
        Notes first = new Notes("first", new Category("API"));
        Notes second = new Notes("second", new Category("API"));

        assertNotEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void nullValuesAreNormalized() {
        Notes note = new Notes(null, null);

        assertEquals("", note.notes());
        assertTrue(note.category().category().isEmpty());
        assertFalse(note.id().isBlank());
        assertTrue(note.createdAt() > 0);
        assertTrue(note.updatedAt() >= note.createdAt());
    }

    @Test
    void withContentPreservesIdAndCreationTime() {
        Notes original = new Notes("hello", new Category("API"));

        Notes updated = original.withContent("updated", new Category("Web"));

        assertEquals(original.id(), updated.id());
        assertEquals(original.createdAt(), updated.createdAt());
        assertEquals("updated", updated.notes());
        assertEquals("Web", updated.category().category());
        assertTrue(updated.updatedAt() >= original.updatedAt());
    }

    @Test
    void keepsProvidedIdAndTimestamps() {
        Notes note = new Notes("id-1", "hello", new Category("API"), 100L, 200L);

        assertEquals("id-1", note.id());
        assertEquals(100L, note.createdAt());
        assertEquals(200L, note.updatedAt());
        assertEquals(0L, note.lastUsedAt());
        assertEquals(0, note.useCount());
        assertFalse(note.pinned());
    }

    @Test
    void markUsedIncrementsUsageAndPreservesIdentity() {
        Notes original = new Notes("hello", new Category("API"));

        Notes used = original.markUsed();

        assertEquals(original.id(), used.id());
        assertEquals(1, used.useCount());
        assertTrue(used.lastUsedAt() > 0);
    }

    @Test
    void withPinnedTogglesPinnedOnly() {
        Notes original = new Notes("hello", new Category("API"));

        Notes pinned = original.withPinned(true);

        assertTrue(pinned.pinned());
        assertEquals(original.id(), pinned.id());
        assertEquals(original.useCount(), pinned.useCount());
    }

    @Test
    void toStringReturnsNoteText() {
        Notes note = new Notes("hello", new Category("API"));

        assertEquals("hello", note.toString());
    }
}
