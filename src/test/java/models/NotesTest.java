package models;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    }

    @Test
    void toStringReturnsNoteText() {
        Notes note = new Notes("hello", new Category("API"));

        assertEquals("hello", note.toString());
    }
}
