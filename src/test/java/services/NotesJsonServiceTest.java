package services;

import com.google.gson.JsonSyntaxException;
import models.Category;
import models.Notes;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotesJsonServiceTest {
    private final NotesJsonService service = new NotesJsonService();

    @Test
    void roundTripsNotes() {
        List<Notes> notes = List.of(
                new Notes("first note", new Category("API")),
                new Notes("second note", new Category(""))
        );

        List<Notes> parsed = service.fromJson(service.toJson(notes));

        assertEquals(notes, parsed);
        assertEquals("API", parsed.get(0).category().category());
    }

    @Test
    void missingCategoryBecomesUncategorized() {
        List<Notes> parsed = service.fromJson("[{\"notes\":\"hello\"}]");

        assertEquals(1, parsed.size());
        assertTrue(parsed.get(0).category().category().isEmpty());
    }

    @Test
    void nullCategoryBecomesUncategorized() {
        List<Notes> parsed = service.fromJson("[{\"notes\":\"hello\",\"category\":null}]");

        assertEquals(1, parsed.size());
        assertTrue(parsed.get(0).category().category().isEmpty());
    }

    @Test
    void skipsNullAndBlankEntries() {
        List<Notes> parsed = service.fromJson("[null,{\"notes\":\"  \"},{\"notes\":\"valid\"}]");

        assertEquals(1, parsed.size());
        assertEquals("valid", parsed.get(0).notes());
    }

    @Test
    void rejectsEmptyContent() {
        assertThrows(IllegalArgumentException.class, () -> service.fromJson(""));
        assertThrows(IllegalArgumentException.class, () -> service.fromJson("   "));
        assertThrows(IllegalArgumentException.class, () -> service.fromJson(null));
    }

    @Test
    void rejectsNullJsonDocument() {
        assertThrows(IllegalArgumentException.class, () -> service.fromJson("null"));
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(JsonSyntaxException.class, () -> service.fromJson("{"));
    }
}
