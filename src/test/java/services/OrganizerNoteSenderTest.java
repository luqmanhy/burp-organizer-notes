package services;

import models.Category;
import models.Notes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrganizerNoteSenderTest {
    @Test
    void formatsNoteWithCategoryPrefix() {
        Notes note = new Notes("check auth bypass", new Category("Auth"));

        assertEquals("[Auth] check auth bypass", OrganizerNoteSender.formatNote(note));
    }

    @Test
    void formatsUncategorizedNoteWithoutPrefix() {
        Notes note = new Notes("check auth bypass", new Category(""));

        assertEquals("check auth bypass", OrganizerNoteSender.formatNote(note));
    }

    @Test
    void keepsExistingNotesAndAppendsNewNote() {
        assertEquals("existing\n[API] new", OrganizerNoteSender.mergeNotes("existing", "[API] new"));
    }

    @Test
    void doesNotDuplicateExistingNote() {
        assertEquals("existing note", OrganizerNoteSender.mergeNotes("existing note", "existing note"));
    }

    @Test
    void handlesBlankExistingNotes() {
        assertEquals("[API] new", OrganizerNoteSender.mergeNotes("   ", "[API] new"));
        assertEquals("[API] new", OrganizerNoteSender.mergeNotes(null, "[API] new"));
    }
}
